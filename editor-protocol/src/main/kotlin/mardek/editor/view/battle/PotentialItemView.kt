package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.PotentialItem
import mardek.editor.view.inventory.ItemView

object PotentialItemView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PotentialItem::class.java))
	val list: BitStructListConnectionView<PotentialItem>

	val operationAdd: BitStructListOperation<PotentialItem>
	val operationRemove: BitStructListOperation<PotentialItem>

	init {
		full.markStructReferenceField(
			null, "item",
			listOf(ItemView.nameOnlyReference), true, true
		)
		full.markSimpleField(null, "chance", true, true)
		full.finishRegistration()

		list = BitStructListConnectionView(1, PotentialItem::class.java, null)
		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
