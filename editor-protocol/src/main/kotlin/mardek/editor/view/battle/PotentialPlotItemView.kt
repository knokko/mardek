package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.PotentialPlotItem
import mardek.editor.view.inventory.PlotItemView

object PotentialPlotItemView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PotentialPlotItem::class.java))
	val list: BitStructListConnectionView<PotentialPlotItem>

	val operationAdd: BitStructListOperation<PotentialPlotItem>
	val operationRemove: BitStructListOperation<PotentialPlotItem>

	init {
		full.markStructReferenceField(
			null, "item",
			listOf(PlotItemView.nameOnlyReference), true, true
		)
		full.markSimpleField(null, "chance", true, true)
		full.finishRegistration()

		list = BitStructListConnectionView(1, PotentialPlotItem::class.java, null)
		operationAdd = list.addOperation()
		operationRemove = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
