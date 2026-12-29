package mardek.editor.client.inventory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.inventory.ItemTypeView

@Composable
fun EditEquipmentSlotComponent(slot: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Edit equipment slot")
				EditComponents.TextFieldRow(slot, "displayName", "Name", 200.dp)
				EditComponents.CheckboxRow(slot, "canBeEmpty", "Can be empty")
				EditComponents.InlineReferenceCollection(
					slot, "itemTypes", "Item types that fit",
					400.dp, ItemTypeView.referenceList,
				) { ItemTypeList(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(slot), goBack) }
	}

	TrackStruct(slot)
}
