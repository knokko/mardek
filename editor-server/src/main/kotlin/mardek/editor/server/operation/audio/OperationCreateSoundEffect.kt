package mardek.editor.server.operation.audio

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.audio.SoundEffect
import java.util.UUID

class OperationCreateSoundEffect : BitServerStructListOperation<SoundEffect> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<SoundEffect>,
		context: BitServerContext
	) {
		controller.structList.add(SoundEffect(
			flashName = "New sound effect", oggData = DUMMY_OGG_DATA.copyOf(), id = UUID.randomUUID(),
		))
		controller.refreshClientConnections()
	}

	companion object {

		private val DUMMY_OGG_DATA = run {
			val input = OperationCreateSoundEffect::class.java.getResourceAsStream("dummy.ogg")!!
			val bytes = input.readAllBytes()
			input.close()
			bytes
		}
	}
}
