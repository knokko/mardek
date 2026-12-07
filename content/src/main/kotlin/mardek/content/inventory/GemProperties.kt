package mardek.content.inventory

import com.github.knokko.bitser.BitStruct
import com.github.knokko.bitser.field.BitField
import com.github.knokko.bitser.field.FloatField
import com.github.knokko.bitser.field.IntegerField
import com.github.knokko.bitser.field.ReferenceField
import mardek.content.particle.ParticleEffect
import mardek.content.stats.PossibleStatusEffect
import java.io.Serializable

/**
 * The item properties that only gemstones have. They basically determine the power & element of Legions gemsplosion
 * skill.
 */
@BitStruct(backwardCompatible = true)
class GemProperties(

	/**
	 * The power of the gemstone. The gemsplosion damage will be proportional to `power - MDEF`.
	 */
	@BitField(id = 0)
	@IntegerField(expectUniform = false, minValue = 1)
	val power: Int,

	/**
	 * The gemsplosion particle effect
	 */
	@BitField(id = 1)
	@ReferenceField(stable = false, label = "particles")
	val particleEffect: ParticleEffect,

	/**
	 * The status effects that the target may get after getting hit by gemsplosion
	 */
	@BitField(id = 2)
	val inflictStatusEffects: ArrayList<PossibleStatusEffect>,

	/**
	 * How much HP gemsplosion will drain from the target (used by Blood Opal). The HP of the attacker will be increased
	 * by `drainHp * damageDealt`.
	 */
	@BitField(id = 3)
	@FloatField(expectMultipleOf = 0.25)
	val drainHp: Float,
) : Serializable {

	override fun toString() = "Gem($power, $drainHp)"
}
