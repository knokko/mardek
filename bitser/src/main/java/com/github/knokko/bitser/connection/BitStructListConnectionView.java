package com.github.knokko.bitser.connection;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BitStructListConnectionView<T> extends BitConnectionView {

	public final Class<T> elementsBaseClass;
	public final BitFlatClassView flatView;
	private final List<BitStructConnectionView> elementsViews = new ArrayList<>();
	private int numOperations;

	private boolean closedRegistration;

	public BitStructListConnectionView(int viewID, Class<T> elementsBaseClass, BitFlatClassView flatView) {
		super(viewID);
		this.elementsBaseClass = Objects.requireNonNull(elementsBaseClass);
		this.flatView = flatView;
		if (flatView != null && flatView.baseClass != elementsBaseClass) {
			throw new IllegalArgumentException("flatView.baseClass must be elementsBaseClass");
		}
	}

	public BitStructListConnectionView(int viewID, BitFlatStructView flatView) {
		//noinspection unchecked
		this(viewID, (Class<T>) flatView.protocol.objectClass, new BitFlatClassView(flatView.protocol.objectClass, flatView));
	}

	private void assertRegistrationIsOpen() {
		if (closedRegistration) throw new IllegalStateException("Registration is already closed");
	}

	public void addElementsView(BitStructConnectionView elementsView) {
		assertRegistrationIsOpen();
		if (elementsViews.stream().anyMatch(otherView -> otherView.localId == elementsView.localId)) {
			throw new IllegalArgumentException("Duplicate local ID " + elementsView.localId);
		}
		this.elementsViews.add(elementsView);
	}

	public BitStructListOperation<T> addOperation() {
		assertRegistrationIsOpen();

		var operation = new BitStructListOperation<>(this, numOperations);
		numOperations += 1;
		return operation;
	}

	public void finishRegistration() {
		assertRegistrationIsOpen();
		closedRegistration = true;
	}

	private void assertRegistrationIsClosed() {
		if (!closedRegistration) throw new IllegalStateException("Registration is still open for " + this);
	}

	public int getNumOperations() {
		assertRegistrationIsClosed();
		return numOperations;
	}

	public List<BitStructConnectionView> getElementsViews() {
		assertRegistrationIsClosed();
		return new ArrayList<>(elementsViews);
	}

	@Override
	public BitServerController initializeController(
			BitServerContext context, Object targetObject, String elementsReferenceLabel, String referenceTargetLabel
	) {
		return new BitServerStructListController<>(
				context, (List<?>) targetObject, elementsBaseClass, referenceTargetLabel
		);
	}

	@Override
	public String toString() {
		return "BitStructListConnectionView(" + localId + ", " + elementsBaseClass + ")";
	}
}
