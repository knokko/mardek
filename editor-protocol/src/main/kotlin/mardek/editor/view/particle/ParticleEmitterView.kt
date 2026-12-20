package mardek.editor.view.particle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.particle.EmissionWaves
import mardek.content.particle.EmitterTransform
import mardek.content.particle.LinearParticleSpawnProperties
import mardek.content.particle.ParticleDynamics
import mardek.content.particle.ParticleEmitter
import mardek.content.particle.ParticleOpacity
import mardek.content.particle.ParticleSize
import mardek.content.particle.ParticleSpawnProperties
import mardek.content.particle.ParticleSprite
import mardek.content.particle.RadialParticleSpawnProperties
import mardek.content.sprite.BcSprite
import mardek.editor.view.audio.SoundEffectView

object ParticleEmitterView {

	val emitter = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleEmitter::class.java)
	)
	val transform = BitStructConnectionView(
		1, BITSER.getProtocol(EmitterTransform::class.java)
	)
	val waves = BitStructConnectionView(
		1, BITSER.getProtocol(EmissionWaves::class.java)
	)
	val spawn = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleSpawnProperties::class.java)
	)
	val linearSpawn = BitStructConnectionView(
		1, BITSER.getProtocol(LinearParticleSpawnProperties::class.java)
	)
	val radialSpawn = BitStructConnectionView(
		1, BITSER.getProtocol(RadialParticleSpawnProperties::class.java)
	)
	val dynamics = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleDynamics::class.java)
	)
	val size = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleSize::class.java)
	)
	val opacity = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleOpacity::class.java)
	)

	val list: BitStructListConnectionView<ParticleEmitter>
	val operationAdd: BitStructListOperation<ParticleEmitter>
	val operationMakeLinear: BitStructOperation
	val operationMakeRadial: BitStructOperation

	init {
		val flatSprite = BitFlatStructView(BITSER.getProtocol(BcSprite::class.java))
		flatSprite.markAllSimpleFields()
		flatSprite.finishRegistration()

		val flatParticleSprite = BitFlatStructView(BITSER.getProtocol(ParticleSprite::class.java))
		flatParticleSprite.markSimpleField(null, "name")
		flatParticleSprite.markStructField(null, "sprite", flatSprite)
		flatParticleSprite.finishRegistration()

		val flat = BitFlatStructView(emitter.protocol)
		flat.markStructField(null, "sprite", flatParticleSprite)
		flat.finishRegistration()

		transform.markAllSimpleFields(true, true)
		transform.finishRegistration()

		waves.markAllSimpleFields(true, true)
		waves.markStructReferenceField(
			null, "delayedSound",
			listOf(SoundEffectView.nameOnlyReference), true, true
		)
		waves.finishRegistration()

		linearSpawn.markAllSimpleFields(true, true)
		linearSpawn.finishRegistration()

		radialSpawn.markAllSimpleFields(true, true)
		radialSpawn.finishRegistration()

		spawn.markAllSimpleFields(true, true)
		spawn.markChildStructField(null, "linear", listOf(linearSpawn), false)
		spawn.markChildStructField(null, "radial", listOf(radialSpawn), false)
		operationMakeLinear = spawn.addOperation()
		operationMakeRadial = spawn.addOperation()

		spawn.finishRegistration()

		dynamics.markAllSimpleFields(true, true)
		dynamics.finishRegistration()

		size.markAllSimpleFields(true, true)
		size.finishRegistration()

		opacity.markAllSimpleFields(true, true)
		opacity.finishRegistration()

		emitter.markChildStructField(null, "transform", listOf(transform), true)
		emitter.markStructReferenceField(
			null, "sprite",
			listOf(ParticleSpriteView.nameOnlyReference), true, true,
		)
		emitter.markChildStructField(null, "waves", listOf(waves), true)
		emitter.markChildStructField(null, "spawn", listOf(spawn), true)
		emitter.markChildStructField(null, "dynamics", listOf(dynamics), true)
		emitter.markChildStructField(null, "size", listOf(size), true)
		emitter.markChildStructField(null, "opacity", listOf(opacity), true)
		emitter.markSimpleField(null, "lifeTime", true, true)
		emitter.markSimpleField(null, "mirror", true, true)
		emitter.finishRegistration()

		list = BitStructListConnectionView<ParticleEmitter>(1, emitter.protocol, flat)
		list.addElementsView(emitter)
		operationAdd = list.addOperation()
		list.finishRegistration()
	}
}
