package mardek.editor.server.operation.battle

import mardek.content.battle.StrategyCriteria
import mardek.content.battle.StrategyEntry
import mardek.content.battle.StrategyPool
import mardek.content.battle.StrategyTarget
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreateStrategyPool : OperationAddElement<StrategyPool>() {

	override fun createElement() = StrategyPool(
		criteria = StrategyCriteria.NONE,
		entries = arrayListOf(StrategyEntry(
				skill = null, item = null, target = StrategyTarget.AnyEnemy, chance = 100)
		),
		id = UUID.randomUUID(),
	)
}
