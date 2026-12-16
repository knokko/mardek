package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.stats.StatsContent

object StatsContentView {

	val statsContent = BitStructConnectionView(
		1, BITSER.getProtocol(StatsContent::class.java)
	)

	init {
		statsContent.markStructListField(
			null, "elements", ElementView.flatList, true
		)
		statsContent.markStructListField(
			null, "elements", ElementView.mainList, true
		)
		statsContent.markStructListField(
			null, "statusEffects", StatusEffectView.flatList, true
		)
		statsContent.markStructListField(
			null, "statusEffects", StatusEffectView.mainList, true
		)
		statsContent.markStructListField(
			null, "creatureTypes", CreatureTypeView.flatList, true
		)
		statsContent.markStructListField(
			null, "creatureTypes", CreatureTypeView.mainList, true
		)
		statsContent.finishRegistration()
	}
}
