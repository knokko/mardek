package mardek.editor.view.area

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.area.AreaContent

object AreaContentView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(AreaContent::class.java))

	init {
		full.markStructListField(
			null, "characterSprites",
			listOf(DirectionalSpritesView.mainList, DirectionalSpritesView.flatList), true,
		)
		full.markStructListField(
			null, "objectSprites",
			listOf(ObjectSpritesView.mainList, ObjectSpritesView.flatList), true,
		)
		full.finishRegistration()
	}
}
