package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.StrategyEntry
import mardek.editor.view.inventory.ItemView
import mardek.editor.view.skills.ActiveSkillView

object StrategyEntryView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(StrategyEntry::class.java))
	val list = BitStructListConnectionView(1, StrategyEntry::class.java, null)

	val operationAdd: BitStructListOperation<StrategyEntry>
	val operationRemove: BitStructListOperation<StrategyEntry>

	init {
		full.markStructReferenceField(
			null, "skill",
			listOf(ActiveSkillView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "item",
			listOf(ItemView.nameOnlyReference), true, true,
		)
		full.markSimpleField(null, "target", true, true)
		full.markSimpleField(null, "chance", true, true)
		full.finishRegistration()

		list.addElementsView(full)
		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.finishRegistration()
	}
}
