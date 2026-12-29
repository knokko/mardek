package mardek.editor.view.ui

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.ui.Font
import mardek.content.ui.Fonts

object FontsView {

	val FONT_NAMES = Fonts::class.java.declaredFields.filter { it.type == Font::class.java }.map { it.name }

	val fonts = BitStructConnectionView(1, BITSER.getProtocol(Fonts::class.java))

	val writeOnlyFont = BitStructConnectionView(1, BITSER.getProtocol(Font::class.java))
	val readOnlyFont = BitStructConnectionView(2, BITSER.getProtocol(Font::class.java))
	val emptyFont = BitStructConnectionView(3, BITSER.getProtocol(Font::class.java))

	init {
		emptyFont.finishRegistration()

		writeOnlyFont.markSimpleField(null, "data", false, true)
		writeOnlyFont.finishRegistration()

		readOnlyFont.markSimpleField(null, "data", true, false)
		readOnlyFont.finishRegistration()

		for (fontName in FONT_NAMES) {
			fonts.markChildStructField(
				null, fontName,
				listOf(writeOnlyFont, readOnlyFont), true,
			)
		}
		fonts.finishRegistration()
	}
}
