package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.CreatureTypeBonus

object CreatureTypeBonusView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(CreatureTypeBonus::class.java))
	val list = BitStructListConnectionView(1, CreatureTypeBonus::class.java, null)
	val operationAdd: BitStructListOperation<CreatureTypeBonus>
	val operationRemove: BitStructListOperation<CreatureTypeBonus>

	init {
		full.markStructReferenceField(
			null, "type", listOf(CreatureTypeView.nameOnlyReference),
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
