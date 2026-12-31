package mardek.editor.server.operation.skill

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.skill.ActiveSkill
import mardek.content.skill.SkillCombatRequirement
import mardek.content.skill.SkillTargetType
import mardek.content.stats.Element
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateElement
import java.util.UUID

class OperationCreateActiveSkill : BitServerStructListOperation<ActiveSkill> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ActiveSkill>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			controller.structList.add(create(elements[0]))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateActiveSkill")
	}

	companion object {

		fun create(element: Element) = ActiveSkill(
			name = "New active skill",
			description = "",
			element = element,
			masteryPoints = 0,
			id = UUID.randomUUID(),
			isMelee = false,
			targetType = SkillTargetType.Single,
			damage = null,
			accuracy = 100,
			manaCost = 0,
			isBreath = false,
			isPositive = false,
			statModifiers = ArrayList(0),
			addStatusEffects = ArrayList(0),
			removeStatusEffects = ArrayList(0),
			revive = 0f,
			particleEffect = null,
			damageSound = null,
			animation = "",
			combatRequirement = SkillCombatRequirement.InCombat,
			delay = 0,
			allParticleEffects = false,
			centered = false,
			arena = false,
			rawSongPower = "",
			changeElement = false,
		)
	}
}
