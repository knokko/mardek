package mardek.editor.server.operation.stats

import mardek.content.stats.CreatureType
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement

class OperationCreateCreatureType : OperationAddElement<CreatureType>() {

	override fun createElement() = CreatureType(
		"NEW", DummySprites.dummyKimSprite(), false, "New"
	)
}
