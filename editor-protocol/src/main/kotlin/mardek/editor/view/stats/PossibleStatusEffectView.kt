package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.PossibleStatusEffect

object PossibleStatusEffectView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PossibleStatusEffect::class.java))
	val list = BitStructListConnectionView<PossibleStatusEffect>(1, full.protocol, null)
	val operationAdd: BitStructListOperation<PossibleStatusEffect>
	val operationRemove: BitStructListOperation<PossibleStatusEffect>

	init {
		full.markStructReferenceField(
			null, "effect", listOf(StatusEffectView.nameOnlyReference),
			true, true,
		)
		full.markSimpleField(null, "chance", true, true)
		full.finishRegistration()

		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
