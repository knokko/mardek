package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.ElementalResistance

object ElementalResistanceView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(ElementalResistance::class.java))
	val list = BitStructListConnectionView<ElementalResistance>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<ElementalResistance>
	val operationRemove: BitStructListOperation<ElementalResistance>

	init {
		full.markStructReferenceField(
			null, "element", listOf(ElementView.nameOnlyReference),
			true, true,
		)
		full.markSimpleField(null, "modifier", true, true)
		full.finishRegistration()

		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
