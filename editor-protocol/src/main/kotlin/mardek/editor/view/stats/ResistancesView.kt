package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.stats.Resistances

object ResistancesView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(Resistances::class.java))

	init {
		full.markStructListField(
			null, "elements",
			listOf(ElementalResistanceView.list), true,
		)
		full.markStructListField(
			null, "effects",
			listOf(EffectResistanceView.list), true,
		)
		full.finishRegistration()
	}
}
