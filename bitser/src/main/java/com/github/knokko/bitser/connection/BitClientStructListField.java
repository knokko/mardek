package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static com.github.knokko.bitser.connection.ConnectionHelper.INVALID_CONTROLLER_ID;
import static com.github.knokko.bitser.connection.ConnectionHelper.NULL_CONTROLLER_ID;

class BitClientStructListField extends BitClientField {

	private record Listener<T>(
			Consumer<BitClientStructList<T>> callback,
			BitStructListConnectionView<T> view
	) {}

	private long serverControllerID = INVALID_CONTROLLER_ID;
	private final BitClientStream.Factory streamFactory;
	private final List<Listener<?>> listeners = new ArrayList<>();

	BitClientStructListField(BitClientStream.Factory streamFactory, BitStructConnectionView view, int fieldID) {
		super(view, fieldID);
		this.streamFactory = streamFactory;
	}

	@Override
	void readFromServerInitial(BitInputStream input) throws Throwable {
		if (view.shouldDownloadDuringInitialization(fieldID)) {
			serverControllerID = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
					0L, Long.MAX_VALUE, input
			);
		}
	}

	private void notifyListeners() {
		for (var listener : listeners) {
			//noinspection unchecked
			var objectListener = (Listener<Object>) listener;

			if (serverControllerID == NULL_CONTROLLER_ID) {
				objectListener.callback.accept(null);
			} else {
				var childStream = streamFactory.createStream(serverControllerID, listener.view.localId);
				//noinspection unchecked
				objectListener.callback.accept(new BitClientStructList<>(
						(BitStructListConnectionView<Object>) listener.view,
						streamFactory,
						childStream
				));
			}
		}
	}

	@Override
	synchronized void postReadFromServerInitial() {
		if (view.shouldDownloadDuringInitialization(fieldID)) notifyListeners();
	}

	@Override
	synchronized void setFromServer(Object newServerValue) {
		long oldControllerID = serverControllerID;
		this.serverControllerID = (Long) newServerValue;
		if (oldControllerID != serverControllerID) notifyListeners();
	}

	@Override
	void save(BitOutputStream output) {
		// Struct list fields cannot be reassigned; only modified
	}

	synchronized <T> Object subscribe(
			BitStructListConnectionView<T> listView,
			Consumer<BitClientStructList<T>> updateStructList
	) {
		var listener = new Listener<>(updateStructList, listView);
		listeners.add(listener);

		if (serverControllerID != INVALID_CONTROLLER_ID) {
			if (serverControllerID == NULL_CONTROLLER_ID) {
				throw new IllegalStateException("Encountered NULL_CONTROLLER_ID");
			}
			var childViews = Objects.requireNonNull(view.getStructListViewsOrNull(fieldID));
			if (!childViews.contains(listView)) {
				throw new IllegalArgumentException("Unexpected view " + listView + "; expected one of " + childViews);
			}
			var childStream = streamFactory.createStream(serverControllerID, listView.localId);
			updateStructList.accept(new BitClientStructList<>(listView, streamFactory, childStream));
		}

		return listener;
	}

	public synchronized void cancelSubscription(Object subscription) {
		//noinspection SuspiciousMethodCalls
		if (!listeners.remove(subscription)) {
			System.err.println("Warning: attempted to cancel missing StructListField subscription " +
					"for field " + fieldID + " of " + view);
		}
	}
}
