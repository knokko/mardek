package mardek.editor.server.operation.stats

import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreateElement : OperationAddElement<Element>() {

	override fun createElement() = Element(
		id = UUID.randomUUID(),
		rawName = "NEW",
		bonusStat = null,
		primaryChar = "N",
		properName = "NEW ELEMENT",
		color = 0,
		damageColor = 0,
		thickSprite = DummySprites.dummyBcSprite(),
		mediumSprite = DummySprites.dummyBcSprite(),
		thinSprite = DummySprites.dummyBcSprite(),
		swingEffect = null,
		spellCastEffect = null,
		spellCastBackground = null,
		chatLogColor = 0,
	)
}
