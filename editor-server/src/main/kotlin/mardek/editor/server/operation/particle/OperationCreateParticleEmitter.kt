package mardek.editor.server.operation.particle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.particle.EmissionWaves
import mardek.content.particle.EmitterTransform
import mardek.content.particle.LinearParticleSpawnProperties
import mardek.content.particle.ParticleDynamics
import mardek.content.particle.ParticleEmitter
import mardek.content.particle.ParticleOpacity
import mardek.content.particle.ParticleSize
import mardek.content.particle.ParticleSpawnProperties
import mardek.content.particle.ParticleSprite
import mardek.editor.server.operation.DummySprites
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class OperationCreateParticleEmitter : BitServerStructListOperation<ParticleEmitter> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<ParticleEmitter>,
		context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val sprites = root.content.battle.particleSprites
			if (sprites.isEmpty()) {
				sprites.add(ParticleSprite("New particle sprite", DummySprites.dummyBcSprite()))
				val controller = context.controllerMapping.getControllerByTarget(sprites) as BitServerStructListController<*>
				controller.refreshClientConnections()
			}

			controller.structList.add(ParticleEmitter(
				transform = EmitterTransform(),
				sprite = sprites[0],
				waves = EmissionWaves(
					delay = Duration.ZERO,
					delayedSound = null,
					period = 1.seconds,
					particlesPerWave = 1,
					numRounds = 1,
				),
				spawn = ParticleSpawnProperties(
					baseX = 0f,
					baseY = 0f,
					shiftX = 0f,
					shiftY = 0f,
					variationX = 0f,
					variationY = 0f,
					shiftVariationX = 0f,
					shiftVariationY = 0f,
					rotation = 0f,
					rotationVariation = 0f,
					rotationMultiplier = 1f,
					linear = LinearParticleSpawnProperties(),
					radial = null,
				),
				dynamics = ParticleDynamics(
					accelerationX = 0f,
					accelerationY = 0f,
					shiftAccelerationX = 0f,
					shiftAccelerationY = 0f,
					radialAcceleration = 0f,
					velocityMultiplierX = 1f,
					velocityMultiplierY = 1f,
					spin = 0f,
				),
				size = ParticleSize(
					baseWidth = 0f,
					baseHeight = 0f,
					shiftWidth = 0f,
					shiftHeight = 0f,
					minSizeMultiplier = 1f,
					maxSizeMultiplier = 1f,
					growX = 1f,
					growY = 1f,
					dynamicGrowX = 0f,
					dynamicGrowY = 0f,
				),
				opacity = ParticleOpacity(
					initial = 1f,
					grow = 0f,
					limit = 1f,
				),
				lifeTime = Duration.ZERO,
				mirror = false,
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateParticleEmitter")
	}
}
