package mardek.editor.server.operation.stats

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites
import java.util.UUID

class OperationCreateElement : BitServerStructListOperation<Element> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<Element>,
		context: BitServerContext
	) {
		synchronized(controller) {
			controller.structList.add(Element(
				id = UUID.randomUUID(),
				rawName = "NEW",
				bonusStat = null,
				primaryChar = "N",
				properName = "NEW ELEMENT",
				color = 0,
				damageColor = 0,
				thickSprite = DummySprites.dummyBcSprite(),
				mediumSprite = DummySprites.dummyBcSprite(),
				thinSprite = DummySprites.dummyBcSprite(),
				swingEffect = null,
				spellCastEffect = null,
				spellCastBackground = null,
				chatLogColor = 0,
			))
			controller.refreshClientConnections()
		}
	}
}
