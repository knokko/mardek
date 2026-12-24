package mardek.editor.server.operation.audio

import mardek.content.audio.MusicCategory
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement

class OperationCreateMusicCategory : OperationAddElement<MusicCategory>() {

	override fun createElement() = MusicCategory("New category", DummySprites.dummyBcSprite())
}
