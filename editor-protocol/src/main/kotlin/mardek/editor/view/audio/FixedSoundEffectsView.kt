package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.audio.FixedSoundEffects

object FixedSoundEffectsView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(FixedSoundEffects::class.java))

	init {
		view.markChildStructField(null, "battle", listOf(BattleSoundEffectsView.view), true)
		view.markChildStructField(null, "ui", listOf(UiSoundEffectsView.view), true)
		view.markChildStructField(null, "openChest", listOf(SoundEffectView.dataOnly), true)
		view.markChildStructField(null, "saveCrystal", listOf(SoundEffectView.dataOnly), true)
		view.finishRegistration()
	}
}
