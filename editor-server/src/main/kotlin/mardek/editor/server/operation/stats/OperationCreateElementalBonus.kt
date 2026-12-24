package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.stats.ElementalDamageBonus
import mardek.editor.server.operation.OperationAddElement

class OperationCreateElementalBonus : BitServerStructListOperation<ElementalDamageBonus> {
	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ElementalDamageBonus>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(ElementalDamageBonus(elements[0], 0.5f))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateElementalBonus")
	}
}
