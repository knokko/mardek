package mardek.editor.server.operation.stats

import mardek.content.stats.StatusEffect
import mardek.editor.server.operation.OperationToggleOptionalStructField
import mardek.editor.view.stats.StatusEffectView

class OperationToggleSkipTurn : OperationToggleOptionalStructField<StatusEffect>(
	StatusEffectView.skipTurn, StatusEffect::class.java, "skipTurn"
) {
	override fun createChildStruct(parentStruct: StatusEffect) = StatusEffect.SkipTurn(
		10, -1, null
	)
}
