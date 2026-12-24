package mardek.editor.server.operation.stats

import mardek.content.stats.StatusEffect
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement
import java.util.UUID

class OperationCreateStatusEffect : OperationAddElement<StatusEffect>() {
	override fun createElement() = StatusEffect(
		abbreviation = "NEW",
		name = "New effect",
		isPositive = false,
		disappearsAfterCombat = false,
		icon = DummySprites.dummyBcSprite(),
		innerTextColor = 0,
		outerTextColor = -1,
		id = UUID.randomUUID(),
	)
}
