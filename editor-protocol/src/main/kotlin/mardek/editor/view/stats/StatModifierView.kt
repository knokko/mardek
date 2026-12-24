package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.StatModifier

object StatModifierView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(StatModifier::class.java))
	val list = BitStructListConnectionView<StatModifier>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<StatModifier>
	val operationRemove: BitStructListOperation<StatModifier>

	init {
		full.markAllSimpleFields(true, true)
		full.finishRegistration()

		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
