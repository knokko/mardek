package mardek.editor.view.particle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.particle.ParticleEffect
import mardek.content.particle.ParticleInheritance
import mardek.editor.view.audio.SoundEffectView

object ParticleView {

	val flatList: BitStructListConnectionView<ParticleEffect>
	val full = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleEffect::class.java)
	)
	val mainList: BitStructListConnectionView<ParticleEffect>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ParticleEffect::class.java)
	)

	val inheritance = BitStructConnectionView(
		1, BITSER.getProtocol(ParticleInheritance::class.java)
	)

	val operationAdd: BitStructListOperation<ParticleEffect>
	val operationToggleInheritance: BitStructOperation

	init {
		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()

		inheritance.markStructReferenceField(
			null, "parent",
			listOf(nameOnlyReference), true, true,
		)
		inheritance.markReferenceCollectionField(
			null, "overrideSprites",
			listOf(ParticleSpriteView.referenceList), true,
		)
		inheritance.finishRegistration()

		val nameOnly = BitFlatStructView(BITSER.getProtocol(ParticleEffect::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<ParticleEffect>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markSimpleField(null, "name", true, true)
		full.markSimpleField(null, "damageDelay", true, true)
		full.markStructReferenceField(
			null, "initialSound",
			listOf(SoundEffectView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "damageSound",
			listOf(SoundEffectView.nameOnlyReference), true, true,
		)
		full.markStructFieldAsFlat(null, "quake", true, true)
		full.markChildStructField(
			null, "inheritance",
			listOf(inheritance), false,
		)
		full.markStructListField(
			null, "emitters",
			listOf(ParticleEmitterView.list), true,
		)
		operationToggleInheritance = full.addOperation()
		full.finishRegistration()

		val flat = BitFlatStructView(BITSER.getProtocol(ParticleEffect::class.java))
		flat.markSimpleField(null, "name")
		flat.finishRegistration()

		mainList = BitStructListConnectionView<ParticleEffect>(1, full.protocol, flat)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()
	}
}
