package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.audio.AudioContent

object AudioContentView {

	val audioContent = BitStructConnectionView(
		1, BITSER.getProtocol(AudioContent::class.java)
	)

	init {
		audioContent.markStructListField(
			null, "effects",
			listOf(SoundEffectView.mainList, SoundEffectView.flatList), true,
		)
		audioContent.markChildStructField(
			null, "fixedEffects",
			listOf(FixedSoundEffectsView.view), true,
		)
		audioContent.markStructListField(
			null, "musicCategories",
			listOf(MusicCategoryView.mainList, MusicCategoryView.flatList), true,
		)
		audioContent.markStructListField(
			null, "musicTracks",
			listOf(MusicTrackView.mainList, MusicTrackView.flatList), true,
		)
		for (trackReference in arrayOf("titleScreenTrack", "gameOverTrack", "defaultBattleTrack", "defaultVictoryTrack")) {
			audioContent.markStructReferenceField(
				null, trackReference,
				listOf(MusicCategoryView.nameOnlyReference), true, true,
			)
		}
		audioContent.finishRegistration()
	}
}
