package mardek.editor.server.operation.battle

import mardek.content.battle.PotentialItem
import mardek.editor.server.operation.OperationAddElement

class OperationCreatePotentialItem : OperationAddElement<PotentialItem>() {

	override fun createElement() = PotentialItem(null, 100)
}
