package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import mardek.content.BITSER
import mardek.content.stats.Element

object ElementView {

	val flatList: BitStructListConnectionView<Element>
	val full = BitStructConnectionView(1, BITSER.getProtocol(Element::class.java))
	val mainList: BitStructListConnectionView<Element>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(Element::class.java)
	)

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		nameOnly.markSimpleField(null, "properName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<Element>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		val flatElementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementInfo.markSimpleField(null, "properName")
		flatElementInfo.markSimpleField(null, "color")
		flatElementInfo.finishRegistration()

		mainList = BitStructListConnectionView<Element>(1, full.protocol, flatElementInfo)
		mainList.addElementsView(full)
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "properName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
