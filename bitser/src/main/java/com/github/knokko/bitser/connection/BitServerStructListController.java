package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;

public class BitServerStructListController<T> extends BitServerController {

	private static final byte[] CANCEL_TOKEN = new byte[0];

	public final List<T> structList;
	final BitStructProtocol elementsProtocol;
	final List<BitStructListConnectionView<T>> nestedViews = new ArrayList<>();
	final List<BitFlatStructListConnectionView<T>> flatViews = new ArrayList<>();
	final List<BitStructConnectionView> elementsViews = new ArrayList<>();
	final List<NestedConnection> nestedConnections = new ArrayList<>();
	final List<FlatConnection> flatConnections = new ArrayList<>();
	private final Semaphore hasFlatUpdatesSemaphore = new Semaphore(0);

	private volatile boolean isClosed;

	public BitServerStructListController(
			BitServerContext context, List<T> structList, BitStructProtocol elementsProtocol
	) {
		super(context);
		this.structList = structList;
		this.elementsProtocol = elementsProtocol;

		var flatUpdateThread = new Thread(this::runFlatUpdateThread);
		flatUpdateThread.setName("BitServerStructListController.runFlatUpdateThread");
		flatUpdateThread.setDaemon(true);
		flatUpdateThread.start();
	}

	@Override
	Object getTargetObject() {
		return structList;
	}

	private void runFlatUpdateThread() {
		while (true) {
			hasFlatUpdatesSemaphore.acquireUninterruptibly();
			hasFlatUpdatesSemaphore.drainPermits();

			if (isClosed) break;

			context.globalLock().readLock().lock();
			try {
				synchronized (this) {
					for (var connection : flatConnections) {
						try {
							connection.toClientQueue.add(connection.generatePacketForClient());
						} catch (Throwable failed) {
							throw new RuntimeException(failed);
						}
					}
				}
			} finally {
				context.globalLock().readLock().unlock();
			}
		}
	}

	@Override
	public void addClient(
			OutputStream toClient, InputStream fromClient, Runnable closeStream,
			Object connectionHandle, int viewID
	) {
		BitInputStream fromClientBits = null;
		if (fromClient != null) fromClientBits = new BitInputStream(fromClient);
		var nestedView = nestedViews.stream().filter(view -> view.localId == viewID).findAny();
		if (nestedView.isPresent()) {
			var connection = new NestedConnection(
					new BitOutputStream(toClient), fromClientBits, closeStream, nestedView.get()
			);

			context.globalLock().readLock().lock();
			try {
				synchronized (this) {
					nestedConnections.add(connection);

					if (connection.view.getNumOperations() > 0) {
						var fromClientThread = new Thread(connection::readFromClient);
						fromClientThread.setName("BitServerStructListController.fromNestedClient");
						fromClientThread.setDaemon(true);
						fromClientThread.start();
					}

					connection.writeToClient();
				}
			} finally {
				context.globalLock().readLock().unlock();
			}
		} else {
			var flatView = flatViews.stream().filter(view -> view.localId == viewID).findAny();
			if (flatView.isEmpty()) throw new UnsupportedOperationException("No view has local ID " + viewID);
			var connection = new FlatConnection(
					new BitOutputStream(toClient), fromClientBits, closeStream,
					flatView.get()
			);

			context.globalLock().readLock().lock();
			try {
				synchronized (this) {
					flatConnections.add(connection);
					connection.writeToClient();
				}
			} finally {
				context.globalLock().readLock().unlock();
			}
		}
	}

	@Override
	public boolean shouldBeBidirectional(int viewID) {
		var nestedView = nestedViews.stream().filter(view -> view.localId == viewID).findAny();
		return nestedView.isPresent() && nestedView.get().getNumOperations() > 0;
	}

	private void checkNoDuplicateLocalIDs(int newViewID) {
		if (nestedViews.stream().anyMatch(
				otherView -> otherView.localId == newViewID
		) || flatViews.stream().anyMatch(
				otherView -> otherView.localId == newViewID
		)) {
			throw new RuntimeException("Duplicate local view ID " + newViewID);
		}
	}

	@Override
	boolean addViewIfNotPresent(BitConnectionView view) {
		if (view instanceof BitStructListConnectionView) {
			@SuppressWarnings("unchecked")
			var listView = (BitStructListConnectionView<T>) view;
			if (listView.elementsProtocol != elementsProtocol) {
				throw new IllegalArgumentException("Protocol mismatch: " + elementsProtocol + " vs " + listView.elementsProtocol);
			}

			if (nestedViews.contains(listView)) return false;
			checkNoDuplicateLocalIDs(listView.localId);
			nestedViews.add(listView);

			for (var elementsView : listView.getElementsViews()) {
				if (!elementsViews.contains(elementsView)) elementsViews.add(elementsView);
			}
		} else {
			@SuppressWarnings("unchecked")
			var listView = (BitFlatStructListConnectionView<T>) view;
			if (listView.elementsView.protocol != elementsProtocol) {
				throw new IllegalArgumentException("Protocol mismatch: " + elementsProtocol + " vs " + listView.elementsView.protocol);
			}

			if (flatViews.contains(listView)) return false;
			checkNoDuplicateLocalIDs(listView.localId);
			flatViews.add(listView);
		}

		return true;
	}

	@Override
	void addOnChangeSemaphoreIfNotPresent(Semaphore semaphore) {
		throw new UnsupportedOperationException("Change semaphores are only supported by struct controllers");
	}

	@Override
	void getChildViews(
			Deque<BitServerControllerMapping.ViewPair> destination,
			Collection<BitServerControllerMapping.SemaphorePair> destinationSemaphores
	) {
		for (var element : structList) {
			for (var view : elementsViews) {
				destination.add(new BitServerControllerMapping.ViewPair(element, view));
			}
			destinationSemaphores.add(new BitServerControllerMapping.SemaphorePair(element, hasFlatUpdatesSemaphore));
		}
	}

	@Override
	void close() {
		for (var connection : nestedConnections) connection.close();
		for (var connection : flatConnections) connection.close();
		isClosed = true;
		hasFlatUpdatesSemaphore.release();
	}

	private byte[] generatePacketForNestedClients() throws Throwable {
		return ConnectionHelper.capture(toClients -> {
			IntegerBitser.encodeUnknownLength(structList.size(), toClients);
			for (var element : structList) {
				var childController = context.controllerMapping().getControllerByTarget(element);
				long controllerID = context.controllerMapping().getIdForController(childController);
				IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						controllerID, 0L, Long.MAX_VALUE, toClients
				);
			}
		});
	}

	public void refreshClientConnections() throws Throwable {
		context.globalLock().readLock().lock();
		try {
			context.controllerMapping().addIfNotPresent(
					context, structList, elementsViews, List.of(hasFlatUpdatesSemaphore)
			);

			var packet = generatePacketForNestedClients();
			for (var connection : nestedConnections) connection.toClientQueue.add(packet);
			hasFlatUpdatesSemaphore.release();
		} finally {
			context.globalLock().readLock().unlock();
		}
	}

	private class NestedConnection {

		final BitOutputStream toClient;
		final BitInputStream fromClient;
		final Runnable closeStream;
		final BitStructListConnectionView<T> view;
		final BlockingQueue<byte[]> toClientQueue = new LinkedBlockingQueue<>();

		NestedConnection(
				BitOutputStream toClient, BitInputStream fromClient, Runnable closeStream,
				BitStructListConnectionView<T> view
		) {
			this.toClient = toClient;
			this.fromClient = fromClient;
			this.closeStream = closeStream;
			this.view = view;
		}

		void writeToClient() {
			byte[] initialBytes;
			try {
				initialBytes = generatePacketForNestedClients();
			} catch (Throwable failed) {
				throw new RuntimeException(failed);
			}

			var toClientThread = new Thread(() -> {
				try {
					toClient.write(initialBytes);
					toClient.flush();

					while (true) {
						var nextPacket = toClientQueue.take();
						if (nextPacket == CANCEL_TOKEN) return;
						toClient.write(nextPacket);
						toClient.flush();
					}
				} catch (Throwable failed) {
					close();
					throw new RuntimeException(failed);
				}
			});
			toClientThread.setName("BitServerStructListController.toNestedClient");
			toClientThread.setDaemon(true);
			toClientThread.start();
		}

		void readFromClient() {
			try {
				//noinspection InfiniteLoopStatement
				while (true) {
					fromClient.read();
					int operationIndex = (int) IntegerBitser.decodeUniformInteger(
							0L, view.getNumOperations() - 1L, fromClient
					);
					@SuppressWarnings("unchecked")
					var operation = (BitServerStructListOperation<T>) context.operationRegistry().getImplementation(view, operationIndex);
					operation.readRequestData(fromClient);
					fromClient.discardCurrentByte();

					context.globalLock().readLock().lock();
					try {
						operation.execute(BitServerStructListController.this, context);
					} finally {
						context.globalLock().readLock().unlock();
					}
				}
			} catch (Throwable failed) {
				if (!(failed instanceof IOException)) {
					System.err.println("StructListController.NestedConnection.readFromClient thread died: " + failed.getMessage());
				}
			} finally {
				close();
			}
		}

		void close() {
			try {
				toClientQueue.add(CANCEL_TOKEN);
				closeStream.run();
				if (fromClient != null) fromClient.close();
				toClient.finish();
			} catch (IOException alreadyClosed) {
				// Do nothing when the connections were already dead/closed
			}
		}
	}

	private class FlatConnection {

		final BitOutputStream toClient;
		final BitInputStream fromClient;
		final Runnable closeStream;
		final BitFlatStructListConnectionView<T> view;
		final BlockingQueue<byte[]> toClientQueue = new LinkedBlockingQueue<>();

		FlatConnection(
				BitOutputStream toClient, BitInputStream fromClient, Runnable closeStream,
				BitFlatStructListConnectionView<T> view
		) {
			this.toClient = toClient;
			this.fromClient = fromClient;
			this.closeStream = closeStream;
			this.view = view;
		}

		private byte[] generatePacketForClient() throws Throwable {
			return ConnectionHelper.capture(toClient -> {
				IntegerBitser.encodeUnknownLength(structList.size(), toClient);
				for (var element : structList) {
					var childController = (BitServerStructController<?>) context.controllerMapping().getControllerByTarget(element);
					long controllerID = context.controllerMapping().getIdForController(childController);
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
							controllerID, 0L, Long.MAX_VALUE, toClient
					);

					for (int fieldID = 0; fieldID < elementsProtocol.getNumFields(); fieldID++) {
						if (view.elementsView.shouldDownloadSimpleField(fieldID)) {
							Object fieldValue;
							childController.lock.readLock().lock();
							try {
								fieldValue = elementsProtocol.getFieldValue(element, fieldID);
							} finally {
								childController.lock.readLock().unlock();
							}
							elementsProtocol.serializeFlatFieldValue(fieldID, toClient, fieldValue);
						}

						var childStruct = view.elementsView.getChildStructOrNull(fieldID);
						if (childStruct != null) {
							throw new UnsupportedOperationException("TODO BITSER: nested structs in flat lists");
						}
					}
				}
			});
		}

		void writeToClient() {
			byte[] initialBytes;
			try {
				initialBytes = generatePacketForClient();
			} catch (Throwable failed) {
				throw new RuntimeException(failed);
			}

			var toClientThread = new Thread(() -> {
				try {
					toClient.write(initialBytes);
					toClient.flush();

					while (true) {
						var nextPacket = toClientQueue.take();
						if (nextPacket == CANCEL_TOKEN) return;
						toClient.write(nextPacket);
						toClient.flush();
					}
				} catch (Throwable failed) {
					close();
					throw new RuntimeException(failed);
				}
			});
			toClientThread.setName("BitServerStructListController.toFlatClient");
			toClientThread.setDaemon(true);
			toClientThread.start();
		}

		void close() {
			try {
				toClientQueue.add(CANCEL_TOKEN);
				closeStream.run();
				if (fromClient != null) fromClient.close();
				toClient.finish();
			} catch (IOException alreadyClosed) {
				// Do nothing when the connections were already dead/closed
			}
		}
	}
}
