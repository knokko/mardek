package mardek.editor.view.particle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.particle.ParticleSprite

object ParticleSpriteView {

	val flatList: BitStructListConnectionView<ParticleSprite>
	val full = BitStructConnectionView(1, BITSER.getProtocol(ParticleSprite::class.java))
	val mainList: BitStructListConnectionView<ParticleSprite>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ParticleSprite::class.java)
	)

	val operationAdd: BitStructListOperation<ParticleSprite>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(ParticleSprite::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<ParticleSprite>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.markStructFieldAsFlat(null, "sprite", true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView<ParticleSprite>(1, full.protocol, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()
	}
}
