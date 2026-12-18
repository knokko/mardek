package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.audio.AudioContent

object AudioContentView {

	val audioContent = BitStructConnectionView(
		1, BITSER.getProtocol(AudioContent::class.java)
	)

	init {
		audioContent.markStructListField(null, "effects", SoundEffectView.mainList, true)
		audioContent.markStructListField(null, "effects", SoundEffectView.flatList, true)
		audioContent.markChildStructField(null, "fixedEffects", listOf(FixedSoundEffectsView.view), true)
		audioContent.markStructListField(null, "musicCategories", MusicCategoryView.mainList, true)
		audioContent.markStructListField(null, "musicCategories", MusicCategoryView.flatList, true)
		audioContent.markStructListField(null, "musicTracks", MusicTrackView.mainList, true)
		audioContent.markStructListField(null, "musicTracks", MusicTrackView.flatList, true)
		for (trackReference in arrayOf("titleScreenTrack", "gameOverTrack", "defaultBattleTrack", "defaultVictoryTrack")) {
			audioContent.markStructReferenceField(
				null, trackReference,
				listOf(MusicCategoryView.nameOnlyReference), true, true,
			)
		}
		audioContent.finishRegistration()
	}
}
