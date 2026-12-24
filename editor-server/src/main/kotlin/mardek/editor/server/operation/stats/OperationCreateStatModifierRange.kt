package mardek.editor.server.operation.stats

import mardek.content.stats.CombatStat
import mardek.content.stats.StatModifierRange
import mardek.editor.server.operation.OperationAddElement

class OperationCreateStatModifierRange : OperationAddElement<StatModifierRange>() {
	override fun createElement() = StatModifierRange(CombatStat.MeleeDefense, 1, 2)
}
