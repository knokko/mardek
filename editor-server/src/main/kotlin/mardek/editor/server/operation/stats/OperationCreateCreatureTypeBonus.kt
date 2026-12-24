package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.stats.CreatureTypeBonus
import mardek.editor.server.operation.OperationAddElement

class OperationCreateCreatureTypeBonus: BitServerStructListOperation<CreatureTypeBonus> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<CreatureTypeBonus>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val creatureTypes = root.content.stats.creatureTypes
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, creatureTypes, ::OperationCreateCreatureType
			)

			controller.structList.add(CreatureTypeBonus(creatureTypes[0], 0.5f))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateCreatureTypeBonus")
	}
}
