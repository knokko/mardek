package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.Content
import mardek.editor.view.area.AreaContentView
import mardek.editor.view.audio.AudioContentView
import mardek.editor.view.battle.BattleContentView
import mardek.editor.view.characters.PlayableCharacterView
import mardek.editor.view.inventory.ItemsContentView
import mardek.editor.view.portrait.PortraitContentView
import mardek.editor.view.skills.SkillsContentView
import mardek.editor.view.stats.StatsContentView
import mardek.editor.view.ui.FontsView
import mardek.editor.view.ui.UiSpritesView

object ContentView {

	val content = BitStructConnectionView(1, BITSER.getProtocol(Content::class.java))

	init {
		content.markChildStructField(null, "areas", listOf(AreaContentView.full), true)
		content.markChildStructField(null, "audio", listOf(AudioContentView.audioContent), true)
		content.markChildStructField(null, "battle", listOf(BattleContentView.view), true)
		content.markChildStructField(null, "fonts", listOf(FontsView.fonts), true)
		content.markChildStructField(null, "items", listOf(ItemsContentView.itemsContent), true)
		content.markChildStructField(null, "portraits", listOf(PortraitContentView.full), true)
		content.markChildStructField(null, "skills", listOf(SkillsContentView.full), true)
		content.markChildStructField(null, "stats", listOf(StatsContentView.statsContent), true)
		content.markChildStructField(null, "ui", listOf(UiSpritesView.all), true)
		content.markStructListField(
			null, "playableCharacters",
			listOf(PlayableCharacterView.mainList, PlayableCharacterView.flatList), true,
		)
		content.finishRegistration()
	}
}
