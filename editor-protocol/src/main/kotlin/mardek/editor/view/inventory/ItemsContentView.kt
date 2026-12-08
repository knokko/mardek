package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.inventory.ItemsContent

object ItemsContentView {

	val itemsContent = BitStructConnectionView(
		1, BITSER.getProtocol(ItemsContent::class.java)
	)

	init {
		itemsContent.markStructListField(null, "itemTypes", ItemTypeView.mainList, true)
		itemsContent.markStructListField(null, "itemTypes", ItemTypeView.flatList, true)
		itemsContent.markStructListField(null, "items", ItemView.list, true)
		itemsContent.finishRegistration()
	}
}
