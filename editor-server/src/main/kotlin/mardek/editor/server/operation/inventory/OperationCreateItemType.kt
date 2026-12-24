package mardek.editor.server.operation.inventory

import mardek.content.inventory.ItemType
import mardek.editor.server.operation.OperationAddElement

class OperationCreateItemType : OperationAddElement<ItemType>() {

	override fun createElement() = ItemType("ITEM TYPE: NEW", -1, "New item type")
}
