package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.sprite.KimSprite
import mardek.content.stats.CreatureType
import mardek.editor.server.operation.DummySprites

class OperationCreateCreatureType : BitServerStructListOperation<CreatureType> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<CreatureType>,
		context: BitServerContext,
	) {
		synchronized(controller) {
			val sprite = KimSprite(DummySprites.DEFAULT_KIM3_DATA, version = 3, importName = "")
			controller.structList.add(CreatureType("NEW", sprite, false, "New"))
			controller.refreshClientConnections()
		}
	}
}
