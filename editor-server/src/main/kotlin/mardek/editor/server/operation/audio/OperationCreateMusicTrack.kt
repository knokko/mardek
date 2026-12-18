package mardek.editor.server.operation.audio

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.audio.MusicCategory
import mardek.content.audio.MusicTrack
import mardek.editor.server.operation.DummySprites
import java.util.UUID
import kotlin.time.Duration

class OperationCreateMusicTrack : BitServerStructListOperation<MusicTrack> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<MusicTrack>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val categories = root.content.audio.musicCategories
			if (categories.isEmpty()) {
				categories.add(MusicCategory("New music category", DummySprites.dummyBcSprite()))
				val categoriesController = context.controllerMapping.getControllerByTarget(categories) as BitServerStructListController<*>
				categoriesController.refreshClientConnections()
			}
			controller.structList.add(MusicTrack(
				id = UUID.randomUUID(),
				displayName = "New music track",
				fileName = "Arena",
				loopAfter = Duration.ZERO,
				category = categories[0],
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) {
			println("Warning: failed to enqueue weapon creation")
		}
	}
}
