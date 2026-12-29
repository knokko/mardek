package mardek.editor.client.inventory


import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import mardek.content.inventory.ItemType
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.template.ReferenceCollectionOverview
import mardek.editor.view.inventory.ItemTypeView

class ItemTypeList(
	collection: BitClientReferenceCollection<ItemType>,
	context: EditorClientContext,
) : ReferenceCollectionOverview<ItemType>(collection) {

	override fun createSourceOptionText(option: ItemType) = option.displayName

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 25.dp),
		) { itemType, _ ->
			BitserText(itemType.displayName)
		})
		sources.add(Source(
			context.itemsContent, null, "itemTypes",
			ItemTypeView.flatList,
		))
	}
}
