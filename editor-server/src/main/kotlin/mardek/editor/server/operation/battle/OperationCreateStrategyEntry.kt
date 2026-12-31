package mardek.editor.server.operation.battle

import mardek.content.battle.StrategyEntry
import mardek.content.battle.StrategyTarget
import mardek.editor.server.operation.OperationAddElement

class OperationCreateStrategyEntry : OperationAddElement<StrategyEntry>() {

	override fun createElement() = StrategyEntry(
		null, null, StrategyTarget.AnyEnemy, 50
	)
}
