package mardek.editor.server.operation.inventory

import mardek.content.ContentWrapper
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites
import java.util.UUID

class OperationCreateSimpleItem: OperationCreateItem("MISC") {

	override fun create(contentWrapper: ContentWrapper, itemType: ItemType, element: Element) = Item(
		id = UUID.randomUUID(),
		displayName = "New item",
		sprite = DummySprites.dummyKimSprite(),
		description = "",
		type = itemType,
		element = element,
		cost = 123,
		equipment = null,
		consumable = null,
	)
}
