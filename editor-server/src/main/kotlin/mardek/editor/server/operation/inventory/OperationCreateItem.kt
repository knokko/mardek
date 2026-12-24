package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerControllerMapping
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateElement

abstract class OperationCreateItem(
	private val preferredItemTypeContains: String
) : BitServerStructListOperation<Item> {

	override fun readRequestData(fromClient: BitInputStream) {}

	protected abstract fun create(
		contentWrapper: ContentWrapper,
		controllerMapping: BitServerControllerMapping,
		itemType: ItemType,
		element: Element,
	): Item

	override fun execute(
		controller: BitServerStructListController<Item>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val contentWrapper = context.rootStruct as ContentWrapper

			val itemTypes = contentWrapper.content.items.itemTypes
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, itemTypes, ::OperationCreateItemType
			)
			val preferredItemType = itemTypes.find { it.displayName.contains(preferredItemTypeContains) }
			val itemType = preferredItemType ?: itemTypes[0]

			val elements = contentWrapper.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(create(contentWrapper, context.controllerMapping, itemType, elements[0]))
			controller.refreshClientConnections()
		}

		if (!wasQueued) {
			println("Warning: failed to enqueue weapon creation")
		}
	}
}
