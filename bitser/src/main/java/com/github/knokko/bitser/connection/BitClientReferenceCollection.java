package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;

public class BitClientReferenceCollection<T> {

	private final BitReferenceCollectionConnectionView view;
	private final BitClientStream stream;

	private T[] elements = null;
	private long[] controllerIDs = null;
	private boolean finishedInitialization;
	private final List<BiConsumer<T[], long[]>> listeners = new ArrayList<>();

	public BitClientReferenceCollection(BitReferenceCollectionConnectionView view, BitClientStream stream) {
		this.view = view;
		this.stream = stream;
	}

	public void start() {
		stream.start(this::processInput);
	}

	private void refreshListFromServer(BitInputStream fromServer) throws Throwable {
		if (!fromServer.read()) return;

		int length = IntegerBitser.decodeUnknownLength(null, "BitClient.StructList", fromServer);

		//noinspection unchecked
		T[] newElements = (T[]) Array.newInstance(view.elementsView.protocol.objectClass, length);
		long[] newControllerIDs = new long[length];

		for (int index = 0; index < length; index++) {
			newControllerIDs[index] = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
					0L, Long.MAX_VALUE, fromServer
			);

			var deserializer = new FlatStructDeserializer(view.elementsView);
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

	public Object subscribe(BiConsumer<T[], long[]> callback) {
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

	public void cancelSubscription(Object subscription) {
		synchronized (listeners) {
			//noinspection SuspiciousMethodCalls
			if (!listeners.remove(subscription)) {
				System.err.println("Attempted to remove missing subscription in BitClient.StructList");
			}
		}
	}

	public void addReference(long controllerID) {
		if (!view.canAddElements) throw new UnsupportedOperationException("Adding elements is forbidden");
		stream.send(toServer -> {
			if (view.canRemoveElements) toServer.write(true);
			IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
					controllerID, 0L, Long.MAX_VALUE, toServer
			);
		});
	}

	public void removeReference(long controllerID) {
		if (!view.canRemoveElements) throw new UnsupportedOperationException("Removing elements is forbidden");
		stream.send(toServer -> {
			if (view.canAddElements) toServer.write(false);
			IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
					controllerID, 0L, Long.MAX_VALUE, toServer
			);
		});
	}

	public void close() {
		stream.close();
	}
}
