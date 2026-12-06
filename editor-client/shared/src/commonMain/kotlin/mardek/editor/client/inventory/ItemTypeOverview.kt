package mardek.editor.client.inventory

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.inventory.ItemType
import mardek.editor.client.component.input.BitserColorFields
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.ItemTypeView

class ItemTypeOverview(list: BitClientStructList<ItemType>) : StructListOverview<ItemType>(list) {

	init {
		columns.add(Column(
			title = "Upper name",
			modifier = Modifier.width(250.dp).padding(horizontal = 10.dp),
		) {
			BitserTextField(it.getSimpleField(null, "displayName"))
		})
		columns.add(Column(
			title = "Nice name",
			modifier = Modifier.width(200.dp).padding(horizontal = 10.dp),
		) {
			BitserTextField(it.getSimpleField(null, "niceName"))
		})
		columns.add(Column(
			title = "Loot space grid color",
			modifier = Modifier.width(300.dp).padding(horizontal = 10.dp),
		) {
			BitserColorFields(it.getSimpleField(null, "gridColor"))
		})

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemTypeView.operationAdd) {} }) {
				Text("Add new")
			}
		}
	}

	override fun getElementView() = ItemTypeView.full
}
