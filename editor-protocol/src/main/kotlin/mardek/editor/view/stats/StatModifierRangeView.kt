package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.StatModifierRange

object StatModifierRangeView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(StatModifierRange::class.java))
	val list = BitStructListConnectionView<StatModifierRange>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<StatModifierRange>
	val operationRemove: BitStructListOperation<StatModifierRange>

	init {
		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
