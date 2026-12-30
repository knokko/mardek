package mardek.editor.view.area

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.sprite.DirectionalSprites

object DirectionalSpritesView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(DirectionalSprites::class.java)
	)
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(DirectionalSprites::class.java)
	)
	val mainList = BitStructListConnectionView(
		1, DirectionalSprites::class.java, null
	)
	val flatList: BitStructListConnectionView<DirectionalSprites>

	val operationAdd: BitStructListOperation<DirectionalSprites>

	init {
		full.markSimpleField(null, "name", true, true)
		full.markStructListFieldAsFlat(null, "sprites", true, true)
		full.finishRegistration()

		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		val flatNameOnly = BitFlatStructView(full.protocol)
		flatNameOnly.markSimpleField(null, "name")
		flatNameOnly.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()

		flatList = BitStructListConnectionView(2, flatNameOnly)
		flatList.finishRegistration()
	}
}
