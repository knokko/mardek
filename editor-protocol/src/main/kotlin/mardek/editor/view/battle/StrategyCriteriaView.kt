package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.battle.StrategyCriteria
import mardek.content.stats.Element
import mardek.content.stats.ElementalResistance
import mardek.content.stats.StatusEffect
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalResistanceView
import mardek.editor.view.stats.StatusEffectView

object StrategyCriteriaView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(StrategyCriteria::class.java)
	)
	val fullFlat = BitFlatStructView(full.protocol)

	init {
		full.markAllSimpleFields(true, true)
		full.markStructReferenceField(
			null, "targetHasEffect",
			listOf(StatusEffectView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "targetMissesEffect",
			listOf(StatusEffectView.nameOnlyReference), true, true,
		)
		full.markChildStructField(
			null, "resistanceAtMost",
			listOf(ElementalResistanceView.full), true,
		)
		full.markChildStructField(
			null, "resistanceAtLeast",
			listOf(ElementalResistanceView.full), true,
		)
		full.markStructReferenceField(
			null, "myElement",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.finishRegistration()

		val flatEffect = BitFlatStructView(BITSER.getProtocol(StatusEffect::class.java))
		flatEffect.markSimpleField(null, "name")
		flatEffect.finishRegistration()

		val flatElement = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElement.markSimpleField(null, "properName")
		flatElement.finishRegistration()

		val flatResistance = BitFlatStructView(BITSER.getProtocol(ElementalResistance::class.java))
		flatResistance.markStructField(null, "element", flatElement)
		flatResistance.markSimpleField(null, "modifier")
		flatResistance.finishRegistration()

		fullFlat.markAllSimpleFields()
		fullFlat.markStructField(null, "targetHasEffect", flatEffect)
		fullFlat.markStructField(null, "targetMissesEffect", flatEffect)
		fullFlat.markStructField(null, "resistanceAtMost", flatResistance)
		fullFlat.markStructField(null, "resistanceAtLeast", flatResistance)
		fullFlat.markStructField(null, "myElement", flatElement)
		fullFlat.finishRegistration()
	}
}
