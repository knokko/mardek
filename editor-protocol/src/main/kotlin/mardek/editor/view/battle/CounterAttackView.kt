package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import mardek.content.BITSER
import mardek.content.battle.CounterAttack
import mardek.editor.view.skills.ActiveSkillView

object CounterAttackView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(CounterAttack::class.java))
	val list = BitStructListConnectionView(1, CounterAttack::class.java, null)

	val operationAdd = list.addOperation()!!
	val operationRemove = list.addOperation()!!

	init {
		full.markStructReferenceField(
			null, "action",
			listOf(ActiveSkillView.nameOnlyReference), true, true,
		)
		full.markSimpleField(null, "chance", true, true)
		full.markSimpleField(null, "target", true, true)
		full.finishRegistration()

		list.addElementsView(full)
		list.finishRegistration()
	}
}
