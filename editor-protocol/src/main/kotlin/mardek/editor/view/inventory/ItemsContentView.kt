package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.inventory.ItemsContent

object ItemsContentView {

	val itemsContent = BitStructConnectionView(
		1, BITSER.getProtocol(ItemsContent::class.java)
	)

	init {
		itemsContent.markStructListField(
			null, "itemTypes",
			listOf(ItemTypeView.mainList, ItemTypeView.flatList), true,
		)
		itemsContent.markStructListField(
			null, "items",
			listOf(ItemView.list), true
		)
		itemsContent.finishRegistration()
	}
}
