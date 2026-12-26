package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.stats.Resistances

object ResistancesView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(Resistances::class.java))

	init {
		view.markStructListField(
			null, "elements",
			listOf(ElementalResistanceView.list), true,
		)
		view.markStructListField(
			null, "effects",
			listOf(EffectResistanceView.list), true,
		)
		view.finishRegistration()
	}
}
