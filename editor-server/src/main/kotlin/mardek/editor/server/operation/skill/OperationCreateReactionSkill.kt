package mardek.editor.server.operation.skill

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.skill.ReactionSkill
import mardek.content.skill.ReactionSkillType
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateElement
import java.util.UUID

class OperationCreateReactionSkill : BitServerStructListOperation<ReactionSkill> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ReactionSkill>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(ReactionSkill(
				name = "New reaction skill",
				description = "",
				element = elements[0],
				masteryPoints = 0,
				id = UUID.randomUUID(),
				type = ReactionSkillType.MeleeAttack,
				enablePoints = 0,
				skillClass = null,
				addFlatDamage = 0,
				addDamageFraction = 0f,
				addCritChance = 0,
				addAccuracy = 0,
				drainHp = 0f,
				absorbMp = 0f,
				elementalBonuses = ArrayList(0),
				addStatusEffects = ArrayList(0),
				removeStatusEffects = ArrayList(0),
				effectiveAgainst = ArrayList(0),
				smitePlus = false,
				soulStrike = false,
				survivor = false,
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateReactionSkill")
	}
}
