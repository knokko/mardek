package mardek.content.battle

import com.github.knokko.bitser.BitStruct
import com.github.knokko.bitser.field.BitField
import com.github.knokko.bitser.field.ReferenceField
import mardek.content.stats.Element
import mardek.content.stats.Resistances
import java.io.Serializable

@BitStruct(backwardCompatible = true)
class ElementalShiftResistanceEntry(

	@BitField(id = 0)
	@ReferenceField(stable = false, label = "elements")
	val element: Element,

	@BitField(id = 1)
	val resistances: Resistances,
) : Serializable
