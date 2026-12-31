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
import mardek.editor.view.stats.ElementView

@Composable
fun EditPlotItemComponent(plotItem: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Edit plot item")
				EditComponents.TextFieldRow(
					plotItem, "displayName", "Name", 250.dp
				)
				EditComponents.KimSpriteRow(plotItem, "sprite", "Sprite")
				EditComponents.TextAreaRows(
					plotItem, "description",
					"Description", 900.dp, 100.dp,
				)
				EditComponents.ReferenceDropdownRow(
					plotItem, "element", "Element", 100.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				EditComponents.IntFieldRow(
					plotItem, "cost", "Cost (price)", 100.dp,
					"gold (only relevant for plot items that can be purchased)",
				)
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(plotItem), goBack) }
	}

	TrackStruct(plotItem)
}
