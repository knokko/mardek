package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static com.github.knokko.bitser.connection.ConnectionHelper.NULL_CONTROLLER_ID;
import static java.lang.Math.toIntExact;

public class BitServerStructController<T> extends BitServerController {

	public final T structInstance;
	final BitStructProtocol protocol;
	final String referenceTargetLabel;
	final List<BitStructConnectionView> views = new ArrayList<>();
	final List<Connection> connections = new ArrayList<>();
	public final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

	public BitServerStructController(
			BitServerContext context, T structInstance,
			BitStructProtocol protocol, String referenceTargetLabel
	) {
		super(context);
		this.structInstance = structInstance;
		this.protocol = protocol;
		this.referenceTargetLabel = referenceTargetLabel;
	}

	@Override
	Object getTargetObject() {
		return structInstance;
	}

	@Override
	public boolean shouldBeBidirectional(int viewID) {
		var view = views.stream().filter(candidate -> candidate.localId == viewID).findAny();
		if (view.isEmpty()) throw new IllegalArgumentException("No view has local ID " + viewID);
		return view.get().hasAtLeastOneUploadableField() || view.get().getNumOperations() > 0;
	}

	@Override
	public void addClient(
			OutputStream toClient, InputStream fromClient, Runnable closeStream,
			Object connectionHandle, int viewID
	) {
		var view = views.stream().filter(candidate -> candidate.localId == viewID).findAny();
		if (view.isEmpty()) throw new IllegalArgumentException("No view has local ID " + viewID);

		BitInputStream fromClientBits = null;
		if (fromClient != null) fromClientBits = new BitInputStream(fromClient);
		var connection = new Connection(view.get(), toClient, fromClientBits, closeStream, connectionHandle);

		boolean shouldReadFromClient = shouldBeBidirectional(viewID);
		if (shouldReadFromClient && fromClient == null) {
			throw new NullPointerException("fromClient is required for " + view);
		}
		if (!shouldReadFromClient && fromClient != null) {
			throw new IllegalArgumentException("fromClient should be null for " + view);
		}

		context.globalLock().readLock().lock();
		try {
			lock.writeLock().lock();
			try {
				connections.removeIf(oldConnection -> oldConnection.wasClosed);
				connections.add(connection);
				if (connection.view.hasAtLeastOneInitiallyDownloadableField()) {
					connection.writeToClient();
				}

				if (shouldReadFromClient) {
					var fromClientThread = new Thread(connection::readFromClient);
					fromClientThread.setName("BitServerStructController.fromClient");
					fromClientThread.setDaemon(true);
					fromClientThread.start();
				}
			} finally {
				lock.writeLock().unlock();
			}
		} finally {
			context.globalLock().readLock().unlock();
		}
	}

	@Override
	boolean addViewIfNotPresent(BitConnectionView view) {
		var structView = (BitStructConnectionView) view;
		if (structView.protocol != protocol) {
			throw new IllegalArgumentException("Protocol mismatch: " + protocol + " vs " + structView.protocol);
		}

		if (views.contains(structView)) return false;
		if (views.stream().anyMatch(otherView -> otherView.localId == view.localId)) {
			throw new IllegalArgumentException("Multiple local views have local ID " + view.localId);
		}
		views.add(structView);
		return true;
	}

	@Override
	void getChildViews(Deque<BitServerControllerMapping.ViewEntry> destination) {
		for (int fieldID = 0; fieldID < protocol.getNumFields(); fieldID++) {
			for (var view : views) {

				var childStructViews = view.getChildStructViewsOrNull(fieldID);
				if (childStructViews != null) {
					String referenceTargetLabel = protocol.getFieldReferenceTargetLabelOrNull(fieldID);
					var childStruct = protocol.getFieldValue(structInstance, fieldID);
					if (childStruct != null) {
						for (var childView : childStructViews) {
							destination.add(new BitServerControllerMapping.ViewEntry(
									childStruct, childView, null, referenceTargetLabel
							));
						}
					}
				}

				var structListViews = view.getStructListViewsOrNull(fieldID);
				if (structListViews != null) {
					String elementsReferenceTargetLabel = protocol.getFieldElementsReferenceTargetLabelOrNull(fieldID);
					@SuppressWarnings("unchecked")
					var structList = (List<T>) protocol.getFieldValue(structInstance, fieldID);
					for (var structListView : structListViews) {
						destination.add(new BitServerControllerMapping.ViewEntry(
								structList, structListView, null, elementsReferenceTargetLabel
						));
					}
				}

				var referenceCollectionViews = view.getReferenceCollectionViewsOrNull(fieldID);
				if (referenceCollectionViews != null) {
					String elementsReferenceLabel = protocol.getFieldElementsReferenceLabelOrNull(fieldID);
					var referenceCollection = (Collection<?>) protocol.getFieldValue(structInstance, fieldID);
					for (var referenceCollectionView : referenceCollectionViews) {
						destination.add(new BitServerControllerMapping.ViewEntry(
								referenceCollection, referenceCollectionView, elementsReferenceLabel, null
						));
					}
				}
			}
		}
	}

	public void refreshClients(boolean[] hasChanges) {
		if (!context.globalLock().isWriteLockedByCurrentThread() && context.globalLock().getReadHoldCount() == 0) {
			throw new IllegalStateException("The global read lock or global write lock must be held while modifying objects");
		}
		if (!lock.isWriteLockedByCurrentThread() && !context.globalLock().isWriteLockedByCurrentThread()) {
			throw new IllegalStateException("The write lock of this controller must be held while modifying this object");
		}
		if (hasChanges == null) {
			hasChanges = new boolean[protocol.getNumFields()];
			Arrays.fill(hasChanges, true);
		}
		for (var connection : connections) connection.refreshClient(hasChanges);
		context.changeNotifier().notify(protocol.objectClass);
	}

	@Override
	public void close() {
		for (var connection : connections) connection.close();
		connections.clear();
	}

	private class Connection {

		private static final byte[] CANCEL_TOKEN = new byte[0];

		final BitStructConnectionView view;
		final OutputStream toClient;
		final BitInputStream fromClient;
		final Runnable closeStream;
		final Object connectionHandle;
		final BlockingQueue<byte[]> toClientQueue = new LinkedBlockingQueue<>();

		volatile boolean wasClosed;

		Connection(
				BitStructConnectionView view, OutputStream toClient, BitInputStream fromClient,
				Runnable closeStream, Object connectionHandle
		) {
			this.view = view;
			this.toClient = toClient;
			this.fromClient = fromClient;
			this.closeStream = closeStream;
			this.connectionHandle = connectionHandle;
		}

		void writeToClient() {
			byte[] initialBytes;
			try {
				initialBytes = ConnectionHelper.capture(initialOutput -> {
					for (int fieldID = 0; fieldID < view.protocol.getNumFields(); fieldID++) {
						if (view.shouldDownloadDuringInitialization(fieldID)) {
							var value = view.protocol.getFieldValue(structInstance, fieldID);
							if (view.protocol.isFieldOptional(fieldID)) {
								initialOutput.write(value != null);
								if (value == null) continue;
							}

							var childStructViews = view.getChildStructViewsOrNull(fieldID);
							var structListViews = view.getStructListViewsOrNull(fieldID);
							var referenceCollectionViews = view.getReferenceCollectionViewsOrNull(fieldID);
							var structReferenceViews = view.getStructReferenceViewsOrNull(fieldID);

							if (
									childStructViews == null && structListViews == null &&
											referenceCollectionViews == null && structReferenceViews == null
							) {
								view.protocol.serializeFlatFieldValue(fieldID, initialOutput, structInstance, value);
							} else {
								var childController = context.controllerMapping().getControllerByTarget(value);
								long childID = context.controllerMapping().getIdForController(childController);
								IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
										childID, 0L, Long.MAX_VALUE, initialOutput
								);
							}
						}
					}
				});
			} catch (Throwable failed) {
				throw new RuntimeException(failed);
			}

			var toClientThread = new Thread(() -> runToClientThread(initialBytes));
			toClientThread.setName("BitServerStructController.writeToClient");
			toClientThread.setDaemon(true);
			toClientThread.start();
		}

		private void runToClientThread(byte[] initialBytes) {
			try {
				toClient.write(initialBytes);
				toClient.flush();

				if (!view.hasAtLeastOneLateDownloadableField()) {
					toClient.close();
					return;
				}

				boolean[] noChanges = new boolean[view.protocol.getNumFields()];
				while (true) {
					var nextPacket = toClientQueue.poll(WRITE_KEEP_ALIVE_TEST_PERIOD, TimeUnit.SECONDS);
					if (nextPacket == null) {
						refreshClient(noChanges);
						continue;
					}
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
		}

		private void refreshClient(boolean[] hasChanges) {
			try {
				byte[] packet = ConnectionHelper.capture(toClients -> {
					for (int fieldID = 0; fieldID < protocol.getNumFields(); fieldID++) {
						if (!view.canDownloadAfterInitialization(fieldID)) continue;
						toClients.write(hasChanges[fieldID]);
						if (!hasChanges[fieldID]) continue;

						var referenceViews = view.getStructReferenceViewsOrNull(fieldID);
						var childViews = view.getChildStructViewsOrNull(fieldID);

						Object newValue = view.protocol.getFieldValue(structInstance, fieldID);

						if (view.protocol.isFieldOptional(fieldID)) {
							toClients.write(newValue != null);
							if (newValue == null) continue;
						}

						if (referenceViews == null && childViews == null) {
							view.protocol.serializeFlatFieldValue(fieldID, toClients, structInstance, newValue);
						} else {
							var controller = context.controllerMapping().getControllerByTarget(newValue);
							var controllerID = context.controllerMapping().getIdForController(controller);
							IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
									controllerID, 0L, Long.MAX_VALUE, toClients
							);
						}
					}
				});
				toClientQueue.add(packet);
			} catch (Throwable shouldNotFail) {
				throw new RuntimeException(shouldNotFail);
			}
		}

		void readFromClient() {
			try {
				int numFields = view.protocol.getNumFields();
				int numOperations = view.getNumOperations();
				Object[] newValues = new Object[numFields];
				boolean[] hasChanges = new boolean[numFields];

				Arrays.fill(newValues, null);
				Arrays.fill(hasChanges, false);

				//noinspection InfiniteLoopStatement
				while (true) {
					if (fromClient.read()) {
						for (int fieldID = 0; fieldID < numFields; fieldID++) {
							var referenceViews = view.getStructReferenceViewsOrNull(fieldID);
							if (!view.canUploadFlat(fieldID)) continue;
							if (!fromClient.read()) continue;

							hasChanges[fieldID] = true;

							if (referenceViews == null) {
								if (!protocol.isFieldOptional(fieldID) || fromClient.read()) {
									newValues[fieldID] = view.protocol.deserializeFlatFieldValue(fieldID, fromClient);
								}
							} else {
								long newControllerID = NULL_CONTROLLER_ID;
								if (!protocol.isFieldOptional(fieldID) || fromClient.read()) {
									newControllerID = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
											0L, Long.MAX_VALUE, fromClient
									);
								}
								newValues[fieldID] = newControllerID;
							}
						}
						fromClient.discardCurrentByte();

						context.globalLock().readLock().lock();
						try {
							lock.writeLock().lock();
							try {
								for (int fieldID = 0; fieldID < numFields; fieldID++) {
									if (hasChanges[fieldID]) {
										var referenceViews = view.getStructReferenceViewsOrNull(fieldID);
										if (referenceViews == null) {
											view.protocol.setFieldValue(structInstance, fieldID, newValues[fieldID]);
										} else {
											long newControllerID = (Long) newValues[fieldID];
											if (newControllerID == NULL_CONTROLLER_ID) {
												view.protocol.setFieldValue(structInstance, fieldID, null);
											} else {
												var newController = (BitServerStructController<?>) context.controllerMapping().getControllerById(newControllerID);
												String expectedReferenceLabel = view.protocol.getFieldReferenceLabel(fieldID);
												if (!expectedReferenceLabel.equals(newController.referenceTargetLabel)) {
													throw new IllegalArgumentException("Expected reference label " + expectedReferenceLabel + "; but got " + newController.referenceTargetLabel);
												}
												view.protocol.setFieldValue(structInstance, fieldID, newController.structInstance);
											}
										}
									}
								}

								refreshClients(hasChanges);
							} finally {
								lock.writeLock().unlock();
							}
						} finally {
							context.globalLock().readLock().unlock();
						}
					} else {
						int operationID = toIntExact(IntegerBitser.decodeUniformInteger(
								0L, numOperations - 1L, fromClient
						));
						@SuppressWarnings("unchecked")
						var operation = (BitServerStructOperation<T>) context.operationRegistry().getImplementation(view, operationID);
						operation.readRequestData(fromClient);
						fromClient.discardCurrentByte();

						context.globalLock().readLock().lock();
						try {
							operation.execute(BitServerStructController.this, context, connectionHandle);
						} finally {
							context.globalLock().readLock().unlock();
						}
					}
				}
			} catch (Throwable failed) {
				close();
				if (!(failed instanceof IOException)) {
					System.err.println("StructController.readFromClient thread died for " + getTargetObject() + ": " + failed.getMessage());
				}
			}
		}

		void close() {
			wasClosed = true;
			toClientQueue.add(CANCEL_TOKEN);
			try {
				closeStream.run();
				if (fromClient != null) fromClient.close();
				toClient.close();
			} catch (IOException alreadyClosed) {
				// Do nothing when the connections were already dead/closed
			}
		}
	}
}
