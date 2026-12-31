package mardek.editor.server.operation.battle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.battle.PotentialPlotItem
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.inventory.OperationCreatePlotItem

class OperationCreatePotentialPlotItem: BitServerStructListOperation<PotentialPlotItem> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<PotentialPlotItem>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper

			val plotItems = root.content.items.plotItems
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, plotItems, ::OperationCreatePlotItem
			)

			controller.structList.add(PotentialPlotItem(plotItems[0], 100))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateCounterAttack")
	}
}
