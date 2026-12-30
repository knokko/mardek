package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class BitServerStructListController<T> extends BitServerController {

	private static final byte[] CANCEL_TOKEN = new byte[0];
	private static final byte[] KEEP_ALIVE_DUMMY_PACKET = ConnectionHelper.captureUnchecked(
			dummy -> dummy.write(false)
	);

	public final List<T> structList;
	final Class<?> elementsBaseClass;
	private final String elementsReferenceTargetLabel;
	final List<BitStructListConnectionView<T>> views = new ArrayList<>();
	final List<BitStructConnectionView> elementsViews = new ArrayList<>();
	final List<Connection> connections = new ArrayList<>();
	private final Set<Class<?>> subscribedForClassChanges = new HashSet<>();
	private final Set<Class<?>> subscribedForClassCollectionChanges = new HashSet<>();
	private final Semaphore hasFlatUpdatesSemaphore = new Semaphore(0);

	private volatile boolean isClosed;

	public BitServerStructListController(
			BitServerContext context, List<T> structList,
			Class<?> elementsBaseClass, String elementsReferenceTargetLabel
	) {
		super(context);
		this.structList = structList;
		this.elementsBaseClass = elementsBaseClass;
		this.elementsReferenceTargetLabel = elementsReferenceTargetLabel;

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
					connections.removeIf(oldConnection -> oldConnection.wasClosed);
					for (var connection : connections) {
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
		var view = views.stream().filter(candidate -> candidate.localId == viewID).findAny();
		if (view.isEmpty()) throw new UnsupportedOperationException("No view has local ID " + viewID);
		var connection = new Connection(
				new BitOutputStream(toClient), fromClientBits, closeStream, view.get()
		);

		context.globalLock().readLock().lock();
		try {
			synchronized (this) {
				connections.removeIf(oldConnection -> oldConnection.wasClosed);
				connections.add(connection);

				if (connection.view.getNumOperations() > 0) {
					var fromClientThread = new Thread(connection::readFromClient);
					fromClientThread.setName("BitServerStructListController.fromClient");
					fromClientThread.setDaemon(true);
					fromClientThread.start();
				}

				connection.writeToClient();
			}
		} finally {
			context.globalLock().readLock().unlock();
		}
	}

	@Override
	public boolean shouldBeBidirectional(int viewID) {
		var view = views.stream().filter(candidate -> candidate.localId == viewID).findAny();
		return view.isPresent() && view.get().getNumOperations() > 0;
	}

	private void checkNoDuplicateLocalIDs(int newViewID) {
		if (views.stream().anyMatch(
				otherView -> otherView.localId == newViewID
		)) {
			throw new RuntimeException("Duplicate local view ID " + newViewID);
		}
	}

	@Override
	boolean addViewIfNotPresent(BitConnectionView view) {
		@SuppressWarnings("unchecked")
		var listView = (BitStructListConnectionView<T>) view;
		if (listView.elementsBaseClass != elementsBaseClass) {
			throw new IllegalArgumentException("Protocol mismatch: " + elementsBaseClass + " vs " + listView.elementsBaseClass);
		}

		if (views.contains(listView)) return false;
		checkNoDuplicateLocalIDs(listView.localId);
		views.add(listView);

		for (var elementsView : listView.getElementsViews()) {
			if (!elementsViews.contains(elementsView)) elementsViews.add(elementsView);
		}

		if (listView.flatView != null) {
			for (var relevantClass : listView.flatView.getInvolvedClasses()) {
				if (subscribedForClassChanges.add(relevantClass)) {
					context.changeNotifier().subscribe(hasFlatUpdatesSemaphore, relevantClass);
				}
			}
			for (var relevantClass : listView.flatView.getInvolvedCollectionClasses()) {
				if (subscribedForClassCollectionChanges.add(relevantClass)) {
					context.changeNotifier().subscribeForCollections(hasFlatUpdatesSemaphore, relevantClass);
				}
			}
		}

		return true;
	}

	@Override
	void getChildViews(Deque<BitServerControllerMapping.ViewEntry> destination) {
		for (var element : structList) {
			for (var view : elementsViews) {
				destination.add(new BitServerControllerMapping.ViewEntry(
						element, view, null, elementsReferenceTargetLabel
				));
			}
		}
	}

	@Override
	void close() {
		for (var connection : connections) connection.close();
		isClosed = true;
		hasFlatUpdatesSemaphore.release();
	}

	public void refreshClientConnections() {
		context.globalLock().readLock().lock();
		try {
			context.controllerMapping().addIfNotPresent(
					context, structList, elementsViews, null, elementsReferenceTargetLabel
			);
			hasFlatUpdatesSemaphore.release();
			context.changeNotifier().notifyForCollections(elementsBaseClass);
		} finally {
			context.globalLock().readLock().unlock();
		}
	}

	private class Connection {

		final BitOutputStream toClient;
		final BitInputStream fromClient;
		final Runnable closeStream;
		final BitStructListConnectionView<T> view;
		final BlockingQueue<byte[]> toClientQueue = new LinkedBlockingQueue<>();

		volatile boolean wasClosed;

		Connection(
				BitOutputStream toClient, BitInputStream fromClient, Runnable closeStream,
				BitStructListConnectionView<T> view
		) {
			this.toClient = toClient;
			this.fromClient = fromClient;
			this.closeStream = closeStream;
			this.view = view;
		}

		private byte[] generatePacketForClient() throws Throwable {
			return ConnectionHelper.capture(toClient -> {
				toClient.write(true);
				IntegerBitser.encodeUnknownLength(structList.size(), toClient);
				for (var element : structList) {
					var childController = (BitServerStructController<?>) context.controllerMapping().getControllerByTarget(element);
					long controllerID = context.controllerMapping().getIdForController(childController);
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
							controllerID, 0L, Long.MAX_VALUE, toClient
					);

					if (view.flatView != null) {
						var serializer = new FlatStructSerializer(context.controllerMapping(), element, view.flatView);
						serializer.serialize(toClient);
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
						var nextPacket = toClientQueue.poll(WRITE_KEEP_ALIVE_TEST_PERIOD, TimeUnit.SECONDS);
						if (nextPacket == null) nextPacket = KEEP_ALIVE_DUMMY_PACKET;
						if (nextPacket == CANCEL_TOKEN) return;
						toClient.write(nextPacket);
						toClient.flush();
					}
				} catch (Throwable failed) {
					close();
					if (!(failed instanceof IOException)) {
						throw new RuntimeException(failed);
					}
				}
			});
			toClientThread.setName("BitServerStructListController.Connection.writeToClient");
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
					System.err.println("StructListController.Connection.readFromClient thread died: " + failed.getMessage());
				}
			} finally {
				close();
			}
		}

		void close() {
			wasClosed = true;
			toClientQueue.add(CANCEL_TOKEN);
			try {
				closeStream.run();
				if (fromClient != null) fromClient.close();
				toClient.finish();
			} catch (IOException alreadyClosed) {
				// Do nothing when the connections were already dead/closed
			}
		}
	}
}
