package mardek.editor.server.operation.inventory

import mardek.content.inventory.EquipmentSlot
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreateEquipmentSlot : OperationAddElement<EquipmentSlot>() {

	override fun createElement() = EquipmentSlot(
		id = UUID.randomUUID(),
		displayName = "New slot",
		itemTypes = ArrayList(0),
		canBeEmpty = true,
	)
}
