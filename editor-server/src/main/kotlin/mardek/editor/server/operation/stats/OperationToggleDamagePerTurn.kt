package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import mardek.content.ContentWrapper
import mardek.content.stats.StatusEffect
import mardek.editor.server.operation.GlobalOperationToggleOptionalStructField
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.particle.OperationCreateParticle
import mardek.editor.view.stats.StatusEffectView

class OperationToggleDamagePerTurn : GlobalOperationToggleOptionalStructField<StatusEffect>(
	StatusEffectView.damagePerTurn, StatusEffect::class.java, "damagePerTurn",
) {
	override fun createChildStruct(parentStruct: StatusEffect, context: BitServerContext): StatusEffect.TurnDamage {
		val content = (context.rootStruct as ContentWrapper).content
		OperationAddElement.ensureNonEmpty(
			context.controllerMapping, content.stats.elements, ::OperationCreateElement
		)
		OperationAddElement.ensureNonEmpty(
			context.controllerMapping, content.battle.particles, ::OperationCreateParticle
		)
		return StatusEffect.TurnDamage(
			0.1f, content.stats.elements[0], content.battle.particles[0], -1
		)
	}
}
