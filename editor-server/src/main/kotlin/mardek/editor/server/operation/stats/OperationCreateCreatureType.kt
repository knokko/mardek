package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.stats.CreatureType
import mardek.editor.server.operation.DummySprites

class OperationCreateCreatureType : BitServerStructListOperation<CreatureType> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<CreatureType>,
		context: BitServerContext,
	) {
		synchronized(controller) {
			controller.structList.add(CreatureType(
				"NEW", DummySprites.dummyKimSprite(), false, "New")
			)
			controller.refreshClientConnections()
		}
	}
}
