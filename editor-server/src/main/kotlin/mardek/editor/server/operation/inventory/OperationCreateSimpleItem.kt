package mardek.editor.server.operation.inventory

import mardek.content.ContentWrapper
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.sprite.KimSprite
import mardek.content.stats.Element
import java.util.UUID

class OperationCreateSimpleItem: OperationCreateItem("MISC") {

	override fun create(contentWrapper: ContentWrapper, sprite: KimSprite, itemType: ItemType, element: Element) = Item(
		id = UUID.randomUUID(),
		displayName = "New item",
		sprite = sprite,
		description = "",
		type = itemType,
		element = element,
		cost = 123,
		equipment = null,
		consumable = null,
	)
}
