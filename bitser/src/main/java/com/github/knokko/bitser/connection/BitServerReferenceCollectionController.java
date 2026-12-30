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

public class BitServerReferenceCollectionController<T> extends BitServerController {

	private static final byte[] CANCEL_TOKEN = new byte[0];
	private static final byte[] KEEP_ALIVE_DUMMY_PACKET = ConnectionHelper.captureUnchecked(
			dummy -> dummy.write(false)
	);

	public final Collection<T> referenceCollection;
	final Class<?> elementsBaseClass;
	private final String elementsReferenceLabel;
	final List<BitReferenceCollectionConnectionView> views = new ArrayList<>();
	final List<Connection> connections = new ArrayList<>();
	private final Set<Class<?>> subscribedForClassChanges = new HashSet<>();
	private final Set<Class<?>> subscribedForClassCollectionChanges = new HashSet<>();
	private final Semaphore hasUpdatesSemaphore = new Semaphore(0);

	private volatile boolean isClosed;

	public BitServerReferenceCollectionController(
			BitServerContext context, Collection<T> referenceCollection,
			Class<?> elementsBaseClass, String elementsReferenceLabel
	) {
		super(context);
		this.referenceCollection = Objects.requireNonNull(referenceCollection);
		this.elementsBaseClass = Objects.requireNonNull(elementsBaseClass);
		this.elementsReferenceLabel = Objects.requireNonNull(elementsReferenceLabel);

		var flatUpdateThread = new Thread(this::runUpdateClientsThread);
		flatUpdateThread.setName("BitServerReferenceCollectionController.runUpdateClientsThread");
		flatUpdateThread.setDaemon(true);
		flatUpdateThread.start();
	}

	@Override
	Object getTargetObject() {
		return referenceCollection;
	}

	private void runUpdateClientsThread() {
		while (true) {
			hasUpdatesSemaphore.acquireUninterruptibly();
			hasUpdatesSemaphore.drainPermits();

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

				if (connection.view.canAddElements || connection.view.canRemoveElements) {
					var fromClientThread = new Thread(connection::readFromClient);
					fromClientThread.setName("BitServerReferenceCollectionController.fromClient");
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
		return view.isPresent() && (view.get().canAddElements || view.get().canRemoveElements);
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
		var listView = (BitReferenceCollectionConnectionView) view;
		if (listView.elementsView.baseClass != elementsBaseClass) {
			throw new IllegalArgumentException(
					"Protocol class mismatch: " + elementsBaseClass + " vs " + listView.elementsView.baseClass
			);
		}

		if (views.contains(listView)) return false;
		checkNoDuplicateLocalIDs(listView.localId);
		views.add(listView);

		for (var relevantClass : listView.elementsView.getInvolvedClasses()) {
			if (subscribedForClassChanges.add(relevantClass)) {
				context.changeNotifier().subscribe(hasUpdatesSemaphore, relevantClass);
			}
		}

		for (var relevantClass : listView.elementsView.getInvolvedCollectionClasses()) {
			if (subscribedForClassCollectionChanges.add(relevantClass)) {
				context.changeNotifier().subscribeForCollections(hasUpdatesSemaphore, relevantClass);
			}
		}

		return true;
	}

	@Override
	void getChildViews(Deque<BitServerControllerMapping.ViewEntry> destination) {}

	@Override
	void close() {
		for (var connection : connections) connection.close();
		isClosed = true;
		hasUpdatesSemaphore.release();
	}

	private class Connection {

		final BitOutputStream toClient;
		final BitInputStream fromClient;
		final Runnable closeStream;
		final BitReferenceCollectionConnectionView view;
		final BlockingQueue<byte[]> toClientQueue = new LinkedBlockingQueue<>();

		volatile boolean wasClosed;

		Connection(
				BitOutputStream toClient, BitInputStream fromClient, Runnable closeStream,
				BitReferenceCollectionConnectionView view
		) {
			this.toClient = toClient;
			this.fromClient = fromClient;
			this.closeStream = closeStream;
			this.view = view;
		}

		private byte[] generatePacketForClient() throws Throwable {
			return ConnectionHelper.capture(toClient -> {
				toClient.write(true);
				IntegerBitser.encodeUnknownLength(referenceCollection.size(), toClient);
				for (var element : referenceCollection) {
					var childController = context.controllerMapping().getControllerByTarget(element);
					long controllerID = context.controllerMapping().getIdForController(childController);
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
							controllerID, 0L, Long.MAX_VALUE, toClient
					);

					var serializer = new FlatStructSerializer(context.controllerMapping(), element, view.elementsView);
					serializer.serialize(toClient);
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
			toClientThread.setName("BitServerReferenceCollectionController.Connection.writeToClient");
			toClientThread.setDaemon(true);
			toClientThread.start();
		}

		void readFromClient() {
			try {
				//noinspection InfiniteLoopStatement
				while (true) {
					boolean isAddition = view.canAddElements;
					if (view.canAddElements && view.canRemoveElements) {
						isAddition = fromClient.read();
					}

					long controllerID = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
							0L, Long.MAX_VALUE, fromClient
					);
					fromClient.discardCurrentByte();

					context.globalLock().readLock().lock();

					try {
						var controller = (BitServerStructController<?>) context.controllerMapping().getControllerById(controllerID);
						var target = controller.getTargetObject();
						if (!elementsBaseClass.isAssignableFrom(target.getClass())) {
							throw new IllegalArgumentException("Attempted to add target with the wrong class");
						}
						if (!elementsReferenceLabel.equals(controller.referenceTargetLabel)) {
							throw new IllegalArgumentException("Attempted to add target with the wrong reference label");
						}

						synchronized (BitServerReferenceCollectionController.this) {

							boolean alreadyHad = false;

							var iterator = referenceCollection.iterator();
							while (iterator.hasNext()) {
								var nextReference = iterator.next();
								if (nextReference == target) {
									alreadyHad = true;
									if (!isAddition) iterator.remove();
								}
							}

							if (isAddition && !alreadyHad) {
								//noinspection unchecked
								referenceCollection.add((T) target);
								hasUpdatesSemaphore.release();
								context.changeNotifier().notifyForCollections(elementsBaseClass);
							}

							if (!isAddition && alreadyHad) {
								hasUpdatesSemaphore.release();
								context.changeNotifier().notifyForCollections(elementsBaseClass);
							}
						}
					} finally {
						context.globalLock().readLock().unlock();
					}
				}
			} catch (Throwable failed) {
				if (!(failed instanceof IOException)) {
					System.err.println("ReferenceCollectionController.Connection.readFromClient thread died: " + failed.getMessage());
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
