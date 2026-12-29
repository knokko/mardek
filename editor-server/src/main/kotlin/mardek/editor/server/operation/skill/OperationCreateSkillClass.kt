package mardek.editor.server.operation.skill

import mardek.content.skill.SkillClass
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement

class OperationCreateSkillClass : OperationAddElement<SkillClass>() {

	override fun createElement() = SkillClass(
		key = "",
		name = "New skill class",
		description = "",
		actions = ArrayList(0),
		icon = DummySprites.dummyKimSprite(),
	)
}
