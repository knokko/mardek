package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.EquipmentSlot

object EquipmentSlotView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(EquipmentSlot::class.java))
	val list: BitStructListConnectionView<EquipmentSlot>

	val operationAdd: BitStructListOperation<EquipmentSlot>

	init {
		full.markSimpleField(null, "displayName", true, true)
		full.markSimpleField(null, "canBeEmpty", true, true)
		full.markReferenceCollectionField(
			null, "itemTypes",
			listOf(ItemTypeView.referenceList), true,
		)
		full.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markSimpleField(null, "displayName")
		flatInfo.markSimpleField(null, "canBeEmpty")
		flatInfo.finishRegistration()

		list = BitStructListConnectionView<EquipmentSlot>(1, flatInfo)
		list.addElementsView(full)
		operationAdd = list.addOperation()
		list.finishRegistration()
	}
}
