package mardek.editor.server.operation.inventory

import mardek.content.inventory.PlotItem
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.util.DummySprites

class OperationCreatePlotItem : OperationAddElement<PlotItem>() {

	override fun createElement() = PlotItem(
		"", DummySprites.dummyKimSprite(), "", null, null
	)
}
