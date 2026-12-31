package mardek.editor.server.operation.battle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.battle.CounterAttack
import mardek.content.battle.StrategyTarget
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.skill.OperationCreateActiveSkill
import mardek.editor.server.operation.skill.OperationCreateSkillClass
import mardek.editor.server.operation.stats.OperationCreateElement

class OperationCreateCounterAttack: BitServerStructListOperation<CounterAttack> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<CounterAttack>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper

			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			val skillClasses = root.content.skills.classes
			var skillClass = skillClasses.firstOrNull { it.actions.isNotEmpty() }
			if (skillClass == null) {
				skillClass = OperationCreateSkillClass().createElement()
				skillClass.actions.add(OperationCreateActiveSkill.create(elements[0]))
				skillClasses.add(skillClass)
				val controller = context.controllerMapping.getControllerByTarget(skillClasses) as BitServerStructListController<*>
				controller.refreshClientConnections()
			}
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, skillClasses, ::OperationCreateSkillClass
			)

			controller.structList.add(CounterAttack(
				action = skillClass.actions[0],
				chance = 10,
				target = StrategyTarget.AnyEnemy,
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateCounterAttack")
	}
}
