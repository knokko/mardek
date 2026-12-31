package mardek.editor.server.operation.battle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.battle.ElementalShiftResistanceEntry
import mardek.content.stats.Resistances
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateElement

class OperationCreateElementalShiftResistanceEntry : BitServerStructListOperation<ElementalShiftResistanceEntry> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ElementalShiftResistanceEntry>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(ElementalShiftResistanceEntry(
				element = elements[0],
				resistances = Resistances(),
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateElementalShiftResistanceEntry")
	}
}
