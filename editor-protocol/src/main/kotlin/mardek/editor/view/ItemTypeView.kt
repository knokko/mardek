package mardek.editor.view

import com.github.knokko.bitser.connection.BitFlatStructListConnectionView
import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.ItemType

object ItemTypeView {

	val nameOnly = BitFlatStructView(BITSER.getProtocol(ItemType::class.java))
	val flatList: BitFlatStructListConnectionView<ItemType>
	val full = BitStructConnectionView(1, BITSER.getProtocol(ItemType::class.java))
	val mainList: BitStructListConnectionView<ItemType>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ItemType::class.java)
	)
	val nameOnlyReferenceList: BitStructListConnectionView<ItemType>

	val operationAdd: BitStructListOperation<ItemType>

	init {
		nameOnly.markSimpleField(null, "displayName")
		nameOnly.finishRegistration()

		flatList = BitFlatStructListConnectionView<ItemType>(2, nameOnly)

		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView<ItemType>(1, full.protocol)
		mainList.addElementsView(full)
		mainList.addElementsView(nameOnly.toRegularView(2))
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()

		nameOnlyReferenceList = BitStructListConnectionView<ItemType>(2, nameOnly.protocol)
		nameOnlyReferenceList.addElementsView(nameOnlyReference)
		nameOnlyReferenceList.finishRegistration()
	}
}
