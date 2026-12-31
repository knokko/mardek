package mardek.editor.server.operation.area

import mardek.content.sprite.ObjectSprites
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.util.DummySprites

class OperationCreateObjectSprites : OperationAddElement<ObjectSprites>() {

	override fun createElement() = ObjectSprites(
		flashName = "New object sprites",
		frames = arrayOf(DummySprites.dummyKimSprite()),
	)
}
