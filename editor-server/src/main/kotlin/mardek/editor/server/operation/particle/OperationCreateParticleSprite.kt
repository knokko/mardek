package mardek.editor.server.operation.particle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.particle.ParticleSprite
import mardek.editor.server.operation.DummySprites

class OperationCreateParticleSprite : BitServerStructListOperation<ParticleSprite> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ParticleSprite>,
		context: BitServerContext
	) {
		controller.structList.add(ParticleSprite("New particle sprite", DummySprites.dummyBcSprite()))
		controller.refreshClientConnections()
	}
}
