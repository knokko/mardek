package mardek.editor.view.ui

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.sprite.BcSprite
import mardek.content.sprite.KimSprite
import mardek.content.ui.UiSprites

object UiSpritesView {

	val KIM_SPRITE_NAMES = UiSprites::class.java.declaredFields.filter {
		it.type == KimSprite::class.java
	}.map { it.name }

	val BC_SPRITE_NAMES = UiSprites::class.java.declaredFields.filter {
		it.type == BcSprite::class.java
	}.map { it.name }

	val all = BitStructConnectionView(1, BITSER.getProtocol(UiSprites::class.java))

	init {
		for (name in KIM_SPRITE_NAMES + BC_SPRITE_NAMES) {
			all.markStructFieldAsFlat(null, name, true, true)
		}
		all.finishRegistration()
	}
}
