package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.ElementalShiftResistanceEntry
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ResistancesView

object ElementalShiftResistanceEntryView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(ElementalShiftResistanceEntry::class.java)
	)
	val list = BitStructListConnectionView(
		1, ElementalShiftResistanceEntry::class.java, null
	)

	val operationAdd: BitStructListOperation<ElementalShiftResistanceEntry>
	val operationRemove: BitStructListOperation<ElementalShiftResistanceEntry>

	init {
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markChildStructField(
			null, "resistances",
			listOf(ResistancesView.full), true,
		)
		full.finishRegistration()

		list.addElementsView(full)
		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.finishRegistration()
	}
}
