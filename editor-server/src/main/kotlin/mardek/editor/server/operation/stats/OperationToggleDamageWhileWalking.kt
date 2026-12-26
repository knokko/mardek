package mardek.editor.server.operation.stats

import mardek.content.stats.StatusEffect
import mardek.editor.server.operation.OperationToggleOptionalStructField
import mardek.editor.view.stats.StatusEffectView

class OperationToggleDamageWhileWalking : OperationToggleOptionalStructField<StatusEffect>(
	StatusEffectView.damageWhileWalking, StatusEffect::class.java, "damageWhileWalking"
) {
	override fun createChildStruct(parentStruct: StatusEffect) = StatusEffect.WalkDamage(
		5, 0.1f, -1
	)
}
