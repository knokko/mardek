package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.PlotItem
import mardek.content.stats.Element
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.sprite.KimSpriteView
import mardek.editor.view.stats.ElementView

object PlotItemView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PlotItem::class.java))
	val nameOnlyReference = BitStructConnectionView(2, full.protocol)
	val mainList: BitStructListConnectionView<PlotItem>
	val flatList: BitStructListConnectionView<PlotItem>

	val operationAdd: BitStructListOperation<PlotItem>

	init {
		full.markAllSimpleFields(true, true)
		full.markStructFieldAsFlat(null, "sprite", true, true)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.finishRegistration()

		val elementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		elementInfo.markSimpleField(null, "properName")
		elementInfo.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		elementInfo.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markSimpleField(null, "displayName")
		flatInfo.markStructField(null, "sprite", KimSpriteView.fullFlat)
		flatInfo.markStructField(null, "element", elementInfo)
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		val flatNameOnly = BitFlatStructView(full.protocol)
		flatNameOnly.markSimpleField(null, "displayName")
		flatNameOnly.finishRegistration()

		flatList = BitStructListConnectionView(2, flatNameOnly)
		flatList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
