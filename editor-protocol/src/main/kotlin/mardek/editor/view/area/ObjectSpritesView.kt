package mardek.editor.view.area

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.sprite.ObjectSprites

object ObjectSpritesView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(ObjectSprites::class.java)
	)
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ObjectSprites::class.java)
	)
	val mainList = BitStructListConnectionView(
		1, ObjectSprites::class.java, null
	)
	val flatList: BitStructListConnectionView<ObjectSprites>

	val operationAdd: BitStructListOperation<ObjectSprites>

	init {
		full.markSimpleField(null, "flashName", true, true)
		full.markStructListFieldAsFlat(null, "frames", true, true)
		full.finishRegistration()

		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		val flatNameOnly = BitFlatStructView(full.protocol)
		flatNameOnly.markSimpleField(null, "flashName")
		flatNameOnly.finishRegistration()

		nameOnlyReference.markSimpleField(null, "flashName", true, false)
		nameOnlyReference.finishRegistration()

		flatList = BitStructListConnectionView(2, flatNameOnly)
		flatList.finishRegistration()
	}
}
