package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

import static com.github.knokko.bitser.connection.ConnectionHelper.INVALID_CONTROLLER_ID;
import static com.github.knokko.bitser.connection.ConnectionHelper.NULL_CONTROLLER_ID;

class BitClientChildStructField extends BitClientField {

	private record Listener(LongConsumer callback) {}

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
				listener.callback.accept(serverControllerID);
			}
		}
	}

	@Override
	synchronized void setFromServer(Object newServerValue) {
		long oldControllerID = serverControllerID;
		this.serverControllerID = (Long) newServerValue;

		if (oldControllerID != serverControllerID) {
			for (var listener : listeners) {
				listener.callback.accept(serverControllerID);
			}
		}
	}

	@Override
	void save(BitOutputStream output) {
		// ClientStructField's cannot be saved; save their BitClient.Struct instead
	}

	synchronized Object subscribeControllerID(LongConsumer updateControllerID) {
		var listener = new Listener(updateControllerID);
		listeners.add(listener);

		if (serverControllerID != INVALID_CONTROLLER_ID) {
			updateControllerID.accept(serverControllerID);
		}

		return listener;
	}

	synchronized Object subscribe(
			Consumer<BitClientStruct> updateChildStruct, BitStructConnectionView childView
	) {
		var childViews = Objects.requireNonNull(this.view.getChildStructViewsOrNull(fieldID));
		if (!childViews.contains(childView)) {
			throw new IllegalArgumentException("Unexpected view " + childView + "; expected one of " + childViews);
		}

		return subscribeControllerID(controllerID -> {
			if (controllerID == NULL_CONTROLLER_ID) {
				updateChildStruct.accept(null);
			} else {
				var childStream = streamFactory.createStream(controllerID, childView.localId);
				updateChildStruct.accept(new BitClientStruct(
						childView, childStream, streamFactory, controllerID
				));
			}
		});
	}

	synchronized void cancelSubscription(Object subscription) {
		//noinspection SuspiciousMethodCalls
		if (!listeners.remove(subscription)) {
			System.err.println("Warning: attempted to cancel missing subscription for field " + fieldID + " of " + view);
		}
	}
}
