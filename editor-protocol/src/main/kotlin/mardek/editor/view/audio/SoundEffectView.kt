package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.audio.SoundEffect

object SoundEffectView {

	val flatList: BitStructListConnectionView<SoundEffect>
	val full = BitStructConnectionView(1, BITSER.getProtocol(SoundEffect::class.java))
	val mainList: BitStructListConnectionView<SoundEffect>
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(SoundEffect::class.java)
	)
	val dataOnly = BitStructConnectionView(
		3, BITSER.getProtocol(SoundEffect::class.java)
	)

	val operationAdd: BitStructListOperation<SoundEffect>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(SoundEffect::class.java))
		nameOnly.markSimpleField(null, "flashName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markSimpleField(null, "flashName", true, true)
		full.markSimpleField(null, "oggData", true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView(1, full.protocol, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "flashName", true, false)
		nameOnlyReference.finishRegistration()

		dataOnly.markSimpleField(null, "oggData", true, true)
		dataOnly.finishRegistration()
	}
}
