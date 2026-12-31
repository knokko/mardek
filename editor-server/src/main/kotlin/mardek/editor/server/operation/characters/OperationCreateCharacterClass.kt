package mardek.editor.server.operation.characters

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.characters.CharacterClass
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.skill.OperationCreateSkillClass

class OperationCreateCharacterClass : BitServerStructListOperation<CharacterClass> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<CharacterClass>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper
			val skillClasses = root.content.skills.classes
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, skillClasses, ::OperationCreateSkillClass
			)

			controller.structList.add(CharacterClass(
				rawName = "new",
				displayName = "New character class",
				skillClass = skillClasses[0],
				equipmentSlots = ArrayList(0),
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateCharacterClass")
	}
}
