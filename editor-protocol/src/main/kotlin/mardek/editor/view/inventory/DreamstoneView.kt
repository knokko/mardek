package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import mardek.content.BITSER
import mardek.content.inventory.Dreamstone

object DreamstoneView {

	val indexOnly = BitStructConnectionView(1, BITSER.getProtocol(Dreamstone::class.java))
	val list = BitStructListConnectionView(1, Dreamstone::class.java, null)
	val referenceList: BitReferenceCollectionConnectionView

	init {
		indexOnly.markSimpleField(null, "index", true, false)
		indexOnly.finishRegistration()

		list.finishRegistration()

		val flatIndexOnly = BitFlatStructView(indexOnly.protocol)
		flatIndexOnly.markSimpleField(null, "index")
		flatIndexOnly.finishRegistration()

		referenceList = BitReferenceCollectionConnectionView(
			1, flatIndexOnly, true, true
		)
	}
}
