package com.github.knokko.bitser.connection;

import com.github.knokko.bitser.IntegerBitser;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static com.github.knokko.bitser.connection.ConnectionHelper.INVALID_CONTROLLER_ID;

public class BitClientReferenceCollectionField extends BitClientField {

	private record Listener<T>(
			Consumer<BitClientReferenceCollection<T>> callback,
			BitReferenceCollectionConnectionView view
	) {}

	private long serverControllerID = INVALID_CONTROLLER_ID;
	private final BitClientStream.Factory streamFactory;
	private final List<Listener<?>> listeners = new ArrayList<>();

	BitClientReferenceCollectionField(BitClientStream.Factory streamFactory, BitStructConnectionView parentView, int fieldID) {
		super(parentView, fieldID);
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
			var childStream = streamFactory.createStream(serverControllerID, listener.view.localId);
			listener.callback.accept(new BitClientReferenceCollection<>(listener.view, childStream));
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
		// Reference list fields cannot be reassigned; only modified
	}

	synchronized <T> Object subscribe(
			BitReferenceCollectionConnectionView collectionView,
			Consumer<BitClientReferenceCollection<T>> updateReferenceCollection
	) {
		var listener = new Listener<>(updateReferenceCollection, collectionView);
		listeners.add(listener);

		if (serverControllerID != INVALID_CONTROLLER_ID) {
			var childViews = Objects.requireNonNull(view.getReferenceCollectionViewsOrNull(fieldID));
			if (!childViews.contains(collectionView)) {
				throw new IllegalArgumentException("Unexpected view " + collectionView + "; expected one of " + childViews);
			}
			var childStream = streamFactory.createStream(serverControllerID, collectionView.localId);
			updateReferenceCollection.accept(new BitClientReferenceCollection<>(collectionView, childStream));
		}

		return listener;
	}

	public synchronized void cancelSubscription(Object subscription) {
		//noinspection SuspiciousMethodCalls
		if (!listeners.remove(subscription)) {
			System.err.println("Warning: attempted to cancel missing ReferenceCollectionField subscription " +
					"for field " + fieldID + " of " + view);
		}
	}
}
