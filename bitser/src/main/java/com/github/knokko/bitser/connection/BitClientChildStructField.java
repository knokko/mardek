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

class BitClientChildStructField extends BitClientField {

	private record Listener(Consumer<BitClientStruct> callback, BitStructConnectionView view) {}

	private long serverControllerID = INVALID_CONTROLLER_ID;
	private final BitClientStream.Factory streamFactory;
	private final List<Listener> listeners = new ArrayList<>();

	BitClientChildStructField(BitClientStream.Factory streamFactory, BitStructConnectionView view, int fieldID) {
		super(view, fieldID);
		this.streamFactory = streamFactory;
	}

	@Override
	void readFromServerInitial(BitInputStream input) throws Throwable {
		if (view.shouldDownloadDuringInitialization(fieldID)) {
			if (view.protocol.isFieldOptional(fieldID) && !input.read()) {
				serverControllerID = NULL_CONTROLLER_ID;
			} else {
				serverControllerID = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
						0L, Long.MAX_VALUE, input
				);
			}
		}
	}

	@Override
	synchronized void postReadFromServerInitial() {
		if (view.shouldDownloadDuringInitialization(fieldID)) {
			for (var listener : listeners) {
				if (serverControllerID == NULL_CONTROLLER_ID) {
					listener.callback.accept(null);
				} else {
					var childStream = streamFactory.createStream(serverControllerID, listener.view.localId);
					listener.callback.accept(new BitClientStruct(
							listener.view,
							childStream,
							streamFactory,
							serverControllerID
					));
				}
			}
		}
	}

	@Override
	synchronized void setFromServer(Object newServerValue) {
		long oldControllerID = serverControllerID;
		this.serverControllerID = (Long) newServerValue;

		if (oldControllerID != serverControllerID) {
			for (var listener : listeners) {
				if (serverControllerID == NULL_CONTROLLER_ID) {
					listener.callback.accept(null);
				} else {
					var childStream = streamFactory.createStream(serverControllerID, listener.view.localId);
					listener.callback.accept(new BitClientStruct(
							listener.view, childStream, streamFactory, serverControllerID
					));
				}
			}
		}
	}

	@Override
	void save(BitOutputStream output) {
		// ClientStructField's cannot be saved; save their BitClient.Struct instead
	}

	synchronized Object subscribe(
			Consumer<BitClientStruct> updateChildStruct, BitStructConnectionView childView
	) {
		var childViews = Objects.requireNonNull(this.view.getChildStructViewsOrNull(fieldID));
		if (!childViews.contains(childView)) {
			throw new IllegalArgumentException("Unexpected view " + childView + "; expected one of " + childViews);
		}
		var listener = new Listener(updateChildStruct, childView);
		listeners.add(listener);

		if (serverControllerID != INVALID_CONTROLLER_ID) {
			if (serverControllerID == NULL_CONTROLLER_ID) {
				updateChildStruct.accept(null);
			} else {
				var childStream = streamFactory.createStream(serverControllerID, childView.localId);
				updateChildStruct.accept(new BitClientStruct(
						listener.view, childStream, streamFactory, serverControllerID
				));
			}
		}

		return listener;
	}

	synchronized void cancelSubscription(Object subscription) {
		//noinspection SuspiciousMethodCalls
		if (!listeners.remove(subscription)) {
			System.err.println("Warning: attempted to cancel missing subscription for field " + fieldID + " of " + view);
		}
	}
}
