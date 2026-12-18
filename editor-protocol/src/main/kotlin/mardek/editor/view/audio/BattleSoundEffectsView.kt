package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.audio.BattleSoundEffects
import mardek.content.audio.SoundEffect

object BattleSoundEffectsView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(BattleSoundEffects::class.java))

	val NAMES = BattleSoundEffects::class.java.declaredFields.filter { it.type == SoundEffect::class.java }.map { it.name }

	init {
		for (fieldName in NAMES) {
			view.markChildStructField(null, fieldName, listOf(SoundEffectView.dataOnly), true)
		}
		view.finishRegistration()
	}
}
