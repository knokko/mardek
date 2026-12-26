package mardek.editor.view.sprite

import com.github.knokko.bitser.connection.BitFlatStructView
import mardek.content.BITSER
import mardek.content.sprite.BcSprite

object BcSpriteView {

	val fullFlat = BitFlatStructView(BITSER.getProtocol(BcSprite::class.java))

	init {
		fullFlat.markAllSimpleFields()
		fullFlat.finishRegistration()
	}
}
