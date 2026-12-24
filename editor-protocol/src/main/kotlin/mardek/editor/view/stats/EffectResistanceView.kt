package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.EffectResistance

object EffectResistanceView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(EffectResistance::class.java))
	val list = BitStructListConnectionView<EffectResistance>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<EffectResistance>
	val operationRemove: BitStructListOperation<EffectResistance>

	init {
		full.markStructReferenceField(
			null, "effect", listOf(StatusEffectView.nameOnlyReference),
			true, true,
		)
		full.markSimpleField(null, "percentage", true, true)
		full.finishRegistration()

		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
