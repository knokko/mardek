package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.audio.SoundEffect
import mardek.content.audio.UiSoundEffects

object UiSoundEffectsView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(UiSoundEffects::class.java))

	val NAMES = UiSoundEffects::class.java.declaredFields.filter { it.type == SoundEffect::class.java }.map { it.name }

	init {
		for (fieldName in NAMES) {
			view.markChildStructField(null, fieldName, listOf(SoundEffectView.dataOnly), true)
		}
		view.finishRegistration()
	}
}
