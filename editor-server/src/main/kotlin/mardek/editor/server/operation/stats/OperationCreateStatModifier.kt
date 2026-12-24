package mardek.editor.server.operation.stats

import mardek.content.stats.CombatStat
import mardek.content.stats.StatModifier
import mardek.editor.server.operation.OperationAddElement

class OperationCreateStatModifier : OperationAddElement<StatModifier>() {

	override fun createElement() = StatModifier(CombatStat.MeleeDefense, 1)
}
