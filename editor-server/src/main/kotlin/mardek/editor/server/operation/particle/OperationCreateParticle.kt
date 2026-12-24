package mardek.editor.server.operation.particle

import mardek.content.particle.ParticleEffect
import mardek.content.util.DurationArray
import mardek.editor.server.operation.OperationAddElement
import kotlin.time.Duration

class OperationCreateParticle : OperationAddElement<ParticleEffect>() {

	override fun createElement() = ParticleEffect(
		name = "New particle effect",
		damageDelay = Duration.ZERO,
		initialSound = null,
		damageSound = null,
		quake = null,
		extraSoundDelays = DurationArray(LongArray(0)),
		inheritance = null,
		emitters = ArrayList(0),
	)
}
