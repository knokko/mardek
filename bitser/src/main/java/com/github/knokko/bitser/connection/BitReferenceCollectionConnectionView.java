package com.github.knokko.bitser.connection;

import java.util.Collection;

public class BitReferenceCollectionConnectionView extends BitConnectionView {

	public final BitFlatStructView elementsView;
	public final boolean canAddElements;
	public final boolean canRemoveElements;

	public BitReferenceCollectionConnectionView(
			int localId, BitFlatStructView elementsView,
			boolean canAddElements, boolean canRemoveElements
	) {
		super(localId);
		this.elementsView = elementsView;
		this.canAddElements = canAddElements;
		this.canRemoveElements = canRemoveElements;
	}

	@Override
	public BitServerController initializeController(
			BitServerContext context, Object targetObject, String elementsReferenceLabel, String referenceTargetLabel
	) {
		return new BitServerReferenceCollectionController<>(
				context, (Collection<?>) targetObject, elementsView.protocol, elementsReferenceLabel
		);
	}
}
