package mardek.editor.view.ui

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.ui.Font
import mardek.content.ui.Fonts

object FontsView {

	val FONT_NAMES = arrayOf(
		"basic1",
		"basic2",
		"large1",
		"large2",
		"ikps",
		"large3",
		"fat",
		"gdm",
		"square",
		"eccentric",
		"weird",
		"digital",
		"sloppy",
		"fatUppercase",
		"fairy",
	)

	val fonts = BitStructConnectionView(1, BITSER.getProtocol(Fonts::class.java))

	val writeOnlyFont = BitStructConnectionView(1, BITSER.getProtocol(Font::class.java))
	val readOnlyFont = BitStructConnectionView(2, BITSER.getProtocol(Font::class.java))

	init {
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
