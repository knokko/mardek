package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.StrategyEntry
import mardek.content.battle.StrategyPool
import mardek.content.inventory.Item
import mardek.content.skill.ActiveSkill

object StrategyPoolView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(StrategyPool::class.java))
	val list: BitStructListConnectionView<StrategyPool>

	val operationAdd: BitStructListOperation<StrategyPool>
	val operationRemove: BitStructListOperation<StrategyPool>

	init {
		full.markChildStructField(
			null, "criteria",
			listOf(StrategyCriteriaView.full), true,
		)
		full.markStructListField(
			null, "entries",
			listOf(StrategyEntryView.list), true,
		)
		full.finishRegistration()

		val flatSkill = BitFlatStructView(BITSER.getProtocol(ActiveSkill::class.java))
		flatSkill.markSimpleField(null, "name")
		flatSkill.finishRegistration()

		val flatItem = BitFlatStructView(BITSER.getProtocol(Item::class.java))
		flatItem.markSimpleField(null, "displayName")
		flatItem.finishRegistration()

		val flatEntry = BitFlatStructView(BITSER.getProtocol(StrategyEntry::class.java))
		flatEntry.markStructField(null, "skill", flatSkill)
		flatEntry.markStructField(null, "item", flatItem)
		flatEntry.finishRegistration()

		val flatPool = BitFlatStructView(full.protocol)
		flatPool.markStructField(null, "criteria", StrategyCriteriaView.fullFlat)
		flatPool.markStructListField(null, "entries", flatEntry)
		flatPool.finishRegistration()

		list = BitStructListConnectionView(1, flatPool)
		list.addElementsView(full)
		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.finishRegistration()
	}
}
