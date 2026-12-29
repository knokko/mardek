package mardek.editor.server.operation.area

import mardek.content.sprite.DirectionalSprites
import mardek.editor.util.DummySprites
import mardek.editor.server.operation.OperationAddElement

class OperationCreateDirectionalSprites : OperationAddElement<DirectionalSprites>() {

	override fun createElement() = DirectionalSprites(
		"New sprites", Array(4) { DummySprites.dummyKimSprite() }
	)
}
