package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.ElementalDamageBonus

object ElementalDamageBonusView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(ElementalDamageBonus::class.java))
	val list = BitStructListConnectionView<ElementalDamageBonus>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<ElementalDamageBonus>
	val operationRemove: BitStructListOperation<ElementalDamageBonus>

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
