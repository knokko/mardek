package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.sprite.KimSprite
import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites

abstract class OperationCreateItem(
	private val preferredItemTypeContains: String
) : BitServerStructListOperation<Item> {

	override fun readRequestData(fromClient: BitInputStream) {}

	protected abstract fun create(
		contentWrapper: ContentWrapper, sprite: KimSprite, itemType: ItemType, element: Element
	): Item?

	override fun execute(
		controller: BitServerStructListController<Item>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val contentWrapper = context.rootStruct as ContentWrapper

			val itemTypes = contentWrapper.content.items.itemTypes
			if (itemTypes.isEmpty()) return@offer
			val preferredItemType = itemTypes.find { it.displayName.contains(preferredItemTypeContains) }
			val itemType = preferredItemType ?: itemTypes[0]

			val elements = contentWrapper.content.stats.elements
			if (elements.isEmpty()) return@offer

			val simpleSprite = KimSprite(DummySprites.DEFAULT_KIM3_DATA, version = 3, importName = "")
			val newItem = create(contentWrapper, simpleSprite, itemType, elements[0]) ?: return@offer

			controller.structList.add(newItem)
			controller.refreshClientConnections()
		}

		if (!wasQueued) {
			println("Warning: failed to enqueue weapon creation")
		}
	}
}
