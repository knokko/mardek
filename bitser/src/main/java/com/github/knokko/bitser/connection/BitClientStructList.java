package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class BitClientStructList<T> {

	private final BitStructListConnectionView<T> view;
	private final BitClientStream.Factory streamFactory;
	private final BitClientStream stream;

	private T[] elements = null;
	private long[] controllerIDs = null;
	private boolean finishedInitialization;
	private final List<BiConsumer<T[], long[]>> listeners = new ArrayList<>();

	public BitClientStructList(
			BitStructListConnectionView<T> view,
			BitClientStream.Factory streamFactory,
			BitClientStream stream
	) {
		this.view = view;
		this.streamFactory = streamFactory;
		this.stream = stream;
	}

	public void start() {
		stream.start(this::processInput);
	}

	private void refreshListFromServer(BitInputStream fromServer) throws Throwable {
		if (!fromServer.read()) return;

		int length = IntegerBitser.decodeUnknownLength(null, "BitClient.StructList", fromServer);
		T[] newElements = null;

		if (view.flatView != null) {
			//noinspection unchecked
			newElements = (T[]) Array.newInstance(view.elementsProtocol.objectClass, length);
		}
		long[] newControllerIDs = new long[length];

		for (int index = 0; index < length; index++) {
			newControllerIDs[index] = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
					0L, Long.MAX_VALUE, fromServer
			);
			if (newElements == null) continue;

			var deserializer = new FlatStructDeserializer(view.flatView);
			//noinspection unchecked
			newElements[index] = (T) deserializer.deserialize(fromServer);
		}

		fromServer.discardCurrentByte();

		synchronized (listeners) {
			finishedInitialization = true;
			this.elements = newElements;
			this.controllerIDs = newControllerIDs;

			for (var listener : listeners) {
				listener.accept(
						elements == null ? null : Arrays.copyOf(elements, elements.length),
						Arrays.copyOf(controllerIDs, controllerIDs.length)
				);
			}
		}
	}

	private void processInput(BitInputStream fromServer) throws Throwable {
		//noinspection InfiniteLoopStatement
		while (true) {
			refreshListFromServer(fromServer);
		}
	}

	public BitClientStruct createConnectionToElement(long controllerID, BitStructConnectionView elementView) {
		var elementViews = view.getElementsViews();
		if (!elementViews.contains(elementView)) {
			throw new IllegalArgumentException("Unexpected view " + elementView + "; expected one of " + elementViews);
		}
		return new BitClientStruct(
				elementView,
				streamFactory.createStream(controllerID, elementView.localId),
				streamFactory,
				controllerID
		);
	}

	public Object subscribeFlat(BiConsumer<T[], long[]> callback) {
		synchronized (listeners) {
			if (finishedInitialization) {
				callback.accept(
						elements == null ? null : Arrays.copyOf(elements, elements.length),
						Arrays.copyOf(controllerIDs, controllerIDs.length)
				);
			}
			listeners.add(callback);
		}

		return callback;
	}

	public Object subscribeNested(Consumer<long[]> callback) {
		return subscribeFlat((_, controllerIDs) -> callback.accept(controllerIDs));
	}

	public void cancelSubscription(Object subscription) {
		synchronized (listeners) {
			//noinspection SuspiciousMethodCalls
			if (!listeners.remove(subscription)) {
				System.err.println("Attempted to remove missing subscription in BitClient.StructList");
			}
		}
	}

	public void executeOperation(BitStructListOperation<?> operation, ConnectionHelper.BitWriter writeRequestData) {
		stream.send(toServer -> {
			toServer.write(false);
			IntegerBitser.encodeUniformInteger(
					operation.operationID(), 0L, view.getNumOperations() - 1L, toServer
			);
			writeRequestData.write(toServer);
		});
	}

	public void close() {
		stream.close();
	}
}
