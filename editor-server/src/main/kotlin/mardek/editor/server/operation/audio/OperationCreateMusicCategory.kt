package mardek.editor.server.operation.audio

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.audio.MusicCategory
import mardek.editor.server.operation.DummySprites

class OperationCreateMusicCategory : BitServerStructListOperation<MusicCategory> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<MusicCategory>,
		context: BitServerContext,
	) {
		synchronized(controller) {
			controller.structList.add(MusicCategory("New category", DummySprites.dummyBcSprite()))
			controller.refreshClientConnections()
		}
	}
}
