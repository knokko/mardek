package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.ItemType

object ItemTypeView {

	val flatList: BitStructListConnectionView<ItemType>
	val full = BitStructConnectionView(1, BITSER.getProtocol(ItemType::class.java))
	val mainList: BitStructListConnectionView<ItemType>
	val referenceList: BitReferenceCollectionConnectionView

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ItemType::class.java)
	)

	val operationAdd: BitStructListOperation<ItemType>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(ItemType::class.java))
		nameOnly.markSimpleField(null, "displayName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<ItemType>(2, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView(1, ItemType::class.java, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()

		referenceList = BitReferenceCollectionConnectionView(
			1, nameOnly, true, true
		)
	}
}
