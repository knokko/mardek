package com.github.knokko.bitser.connection;

import java.util.Collection;

public class BitReferenceCollectionConnectionView extends BitConnectionView {

	public final BitFlatClassView elementsView;
	public final boolean canAddElements;
	public final boolean canRemoveElements;

	public BitReferenceCollectionConnectionView(
			int localId, BitFlatClassView elementsView,
			boolean canAddElements, boolean canRemoveElements
	) {
		super(localId);
		this.elementsView = elementsView;
		this.canAddElements = canAddElements;
		this.canRemoveElements = canRemoveElements;
	}

	public BitReferenceCollectionConnectionView(
			int localId, BitFlatStructView elementsView,
			boolean canAddElements, boolean canRemoveElements
	) {
		this(
				localId, new BitFlatClassView(elementsView.protocol.objectClass, elementsView),
				canAddElements, canRemoveElements
		);
	}

	@Override
	public BitServerController initializeController(
			BitServerContext context, Object targetObject, String elementsReferenceLabel, String referenceTargetLabel
	) {
		return new BitServerReferenceCollectionController<>(
				context, (Collection<?>) targetObject, elementsView.baseClass, elementsReferenceLabel
		);
	}
}
