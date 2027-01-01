package mardek.editor.client.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.editor.client.EditorClientContext

abstract class InlineFlatStructListOverview<T>(
	list: BitClientStructList<T>,
	context: EditorClientContext,
) : FlatStructListOverview<T>(list, context) {

	@Composable
	override fun RenderList(elements: Array<T>, controllerIDs: LongArray) {
		Column {
			Row(modifier = Modifier.padding(bottom = 12.dp).background(Color.LightGray).fillMaxWidth()) {
				for (column in columns) {
					Column(modifier = column.modifier.padding(vertical = 5.dp)) {
						Text(column.title, fontSize = 1.1.em, modifier = Modifier.padding(start = 5.dp))
					}
				}
			}

			for (index in elements.indices) {
				RenderInnerRow(elements[index], controllerIDs[index])
			}

			if (bottomButtons.isNotEmpty()) {
				Row(modifier = Modifier.padding(top = 10.dp).background(Color.LightGray).fillMaxWidth()) {
					for (button in bottomButtons) button(this)
				}
			}
		}
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<T>, controllerIDs: LongArray) {
		for (screen in editScreens) {
			val controllerToEdit = screen.controllerToEdit.value ?: continue

			Dialog(
				onDismissRequest = { screen.controllerToEdit.value = null },
				properties = DialogProperties(usePlatformDefaultWidth = false),
			) {
				Card(modifier = Modifier.width(1200.dp).height(600.dp)) {
					val element = list.createConnectionToElement(controllerToEdit, screen.view)
					screen.renderContent(element, context) { screen.controllerToEdit.value = null }
				}
			}
		}
		RenderList(elements, controllerIDs)
	}
}
