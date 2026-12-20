package mardek.editor.server.operation.particle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.particle.ParticleEffect
import mardek.content.util.DurationArray
import kotlin.time.Duration

class OperationCreateParticle : BitServerStructListOperation<ParticleEffect> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ParticleEffect>,
		context: BitServerContext
	) {
		controller.structList.add(ParticleEffect(
			name = "New particle effect",
			damageDelay = Duration.ZERO,
			initialSound = null,
			damageSound = null,
			quake = null,
			extraSoundDelays = DurationArray(LongArray(0)),
			inheritance = null,
			emitters = ArrayList(0),
		))
		controller.refreshClientConnections()
	}
}
