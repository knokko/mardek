package mardek.editor.server.operation.audio

import mardek.content.audio.SoundEffect
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreateSoundEffect : OperationAddElement<SoundEffect>() {

	override fun createElement() = SoundEffect(
		flashName = "New sound effect", oggData = DUMMY_OGG_DATA.copyOf(), id = UUID.randomUUID(),
	)

	companion object {

		private val DUMMY_OGG_DATA = run {
			val input = OperationCreateSoundEffect::class.java.getResourceAsStream("dummy.ogg")!!
			val bytes = input.readAllBytes()
			input.close()
			bytes
		}
	}
}
