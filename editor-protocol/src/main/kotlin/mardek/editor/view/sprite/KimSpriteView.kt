package mardek.editor.view.sprite

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.sprite.KimSprite

object KimSpriteView {

	val fullFlat = BitFlatStructView(BITSER.getProtocol(KimSprite::class.java))

	init {
		fullFlat.markAllSimpleFields()
		fullFlat.finishRegistration()
	}
}
