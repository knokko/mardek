package mardek.content.animation

import com.github.knokko.bitser.BitStruct
import com.github.knokko.bitser.field.BitField
import com.github.knokko.bitser.field.ReferenceField
import java.io.Serializable

/**
 * Represents the skeleton + animations + skin of a combatant, which is pretty much all the information that is needed
 * to render a combatant.
 */
@BitStruct(backwardCompatible = true)
class CombatantAnimations(

	/**
	 * The skeleton and animations of the combatant. The skeleton contains all the animations, as well as the sprites
	 * for every skin.
	 *
	 * Many monsters share their skeleton with a couple of other monsters (e.g. zombie monster and the standard monster
	 * share their skeleton). When the `skeleton` is shared, each monster will have a different `skin` that causes the
	 * renderer to pick different sprites.
	 */
	@BitField(id = 0)
	@ReferenceField(stable = false, label = "combatant skeletons")
	val skeleton: CombatantSkeleton,

	/**
	 * The skin of the monster, or the empty string if not applicable.
	 * Skins are mostly meaningful when multiple monsters share the same skeleton.
	 */
	@BitField(id = 1)
	val skin: String,

	/**
	 * The 'root' animation/transformation matrix that is applied *before* the animation matrices of [skeleton]
	 */
	@BitField(id = 2)
	val rootMatrix: AnimationMatrix,
) : Serializable {
	constructor() : this(CombatantSkeleton(), "", AnimationMatrix.DEFAULT)

	operator fun get(name: String) = skeleton[name]
}
