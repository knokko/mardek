package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.Element
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.sprite.BcSpriteView

object ElementView {

	val flatList: BitStructListConnectionView<Element>
	val full = BitStructConnectionView(1, BITSER.getProtocol(Element::class.java))
	val mainList: BitStructListConnectionView<Element>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(Element::class.java)
	)

	val operationAdd: BitStructListOperation<Element>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		nameOnly.markSimpleField(null, "properName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<Element>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		for (spriteField in arrayOf("thickSprite", "thinSprite", "mediumSprite", "swingEffect", "spellCastBackground")) {
			full.markStructFieldAsFlat(null, spriteField, true, true)
		}
		full.markStructReferenceField(
			null, "weakAgainst",
			listOf(nameOnlyReference), true, true
		)
		full.markStructReferenceField(
			null, "spellCastEffect",
			listOf(ParticleView.nameOnlyReference), true, true
		)
		full.finishRegistration()

		val flatElementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementInfo.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		flatElementInfo.markSimpleField(null, "properName")
		flatElementInfo.finishRegistration()

		mainList = BitStructListConnectionView<Element>(1, full.protocol, flatElementInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "properName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
