package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.stats.StatsContent
import mardek.editor.view.characters.CharacterClassView

object StatsContentView {

	val statsContent = BitStructConnectionView(
		1, BITSER.getProtocol(StatsContent::class.java)
	)

	init {
		statsContent.markStructListField(
			null, "elements",
			listOf(ElementView.flatList, ElementView.mainList), true,
		)
		statsContent.markStructListField(
			null, "statusEffects",
			listOf(StatusEffectView.flatList, StatusEffectView.mainList), true,
		)
		statsContent.markStructListField(
			null, "creatureTypes",
			listOf(CreatureTypeView.flatList, CreatureTypeView.mainList), true,
		)
		statsContent.markStructListField(
			null, "classes",
			listOf(CharacterClassView.flatList, CharacterClassView.mainList), true,
		)
		statsContent.finishRegistration()
	}
}
