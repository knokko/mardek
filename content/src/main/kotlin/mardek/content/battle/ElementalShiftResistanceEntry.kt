package mardek.content.battle

import com.github.knokko.bitser.BitStruct
import com.github.knokko.bitser.field.BitField
import com.github.knokko.bitser.field.ReferenceField
import mardek.content.stats.Element
import mardek.content.stats.Resistances
import java.io.Serializable

/**
 * For monsters that can change their own element (Master Stone and Karnos),
 * this class is used to denote their [Resistances] when their *current element* is [element].
 */
@BitStruct(backwardCompatible = true)
class ElementalShiftResistanceEntry(

	/**
	 * The [resistances] will be applied when the current element of the monster is [element]
	 */
	@BitField(id = 0)
	@ReferenceField(stable = false, label = "elements")
	val element: Element,

	/**
	 * The [Resistances] when the current element of the monster is [element]
	 */
	@BitField(id = 1)
	val resistances: Resistances,
) : Serializable
