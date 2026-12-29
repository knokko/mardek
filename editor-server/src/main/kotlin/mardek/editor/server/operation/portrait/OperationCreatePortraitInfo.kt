package mardek.editor.server.operation.portrait

import mardek.content.portrait.PortraitInfo
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreatePortraitInfo : OperationAddElement<PortraitInfo>() {

	override fun createElement() = PortraitInfo(
		flashName =  "new portrait",
		rootSkin = "hum",
		faceSkin = "mardek",
		hairSkin = "mardek",
		eyeSkin = "blue",
		eyeBrowSkin = "brown",
		mouthSkin = "",
		armorSkin = "platemail",
		robeSkin = "",
		faceMask = "",
		ethnicitySkin = "1",
		voiceStyle = null,
		elementalBackground = null,
		id = UUID.randomUUID(),
	)
}
