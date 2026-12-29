package mardek.editor.server.operation.skill

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.skill.PassiveSkill
import mardek.content.stats.Resistances
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateElement
import java.util.UUID

class OperationCreatePassiveSkill : BitServerStructListOperation<PassiveSkill> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<PassiveSkill>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(PassiveSkill(
				name = "New passive skill",
				description = "",
				element = elements[0],
				masteryPoints = 0,
				id = UUID.randomUUID(),
				enablePoints = 0,
				hpModifier = 0f,
				mpModifier = 0f,
				statModifiers = ArrayList(0),
				resistances = Resistances(),
				autoEffects = HashSet(0),
				sosEffects = HashSet(0),
				experienceModifier = 0f,
				masteryModifier = 0,
				goldModifier = 0,
				addLootChance = 0,
				skillClass = null,
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreatePassiveSkill")
	}
}
