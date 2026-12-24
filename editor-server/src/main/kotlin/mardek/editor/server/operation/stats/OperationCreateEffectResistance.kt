package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.stats.EffectResistance
import mardek.editor.server.operation.OperationAddElement

class OperationCreateEffectResistance : BitServerStructListOperation<EffectResistance> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<EffectResistance>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val statusEffects = root.content.stats.statusEffects
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, statusEffects, ::OperationCreateStatusEffect
			)

			controller.structList.add(EffectResistance(statusEffects[0], 50))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateEffectResistance")
	}
}
