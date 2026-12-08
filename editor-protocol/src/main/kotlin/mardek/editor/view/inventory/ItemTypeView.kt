package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.ItemType

object ItemTypeView {

	val flatList: BitStructListConnectionView<ItemType>
	val full = BitStructConnectionView(1, BITSER.getProtocol(ItemType::class.java))
	val mainList: BitStructListConnectionView<ItemType>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ItemType::class.java)
	)

	val operationAdd: BitStructListOperation<ItemType>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(ItemType::class.java))
		nameOnly.markSimpleField(null, "displayName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<ItemType>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView<ItemType>(1, full.protocol, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
