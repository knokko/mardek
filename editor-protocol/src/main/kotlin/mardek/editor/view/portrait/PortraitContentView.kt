package mardek.editor.view.portrait

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.portrait.PortraitContent

object PortraitContentView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PortraitContent::class.java))

	init {
		full.markStructListField(
			null, "info",
			listOf(PortraitInfoView.list), true,
		)
		full.finishRegistration()
	}
}
