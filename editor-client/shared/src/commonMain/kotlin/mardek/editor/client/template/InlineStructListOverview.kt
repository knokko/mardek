package mardek.editor.client.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientStructList

abstract class InlineStructListOverview<T>(list: BitClientStructList<T>) : StructListOverview<T>(list) {

	@Composable
	override fun RenderList(controllerIDs: List<Long>) {
		Column {
			Row(modifier = Modifier.padding(bottom = 12.dp).background(Color.LightGray).fillMaxWidth()) {
				for (column in columns) {
					Column(modifier = column.modifier.padding(vertical = 5.dp)) {
						Text(column.title, fontSize = 1.1.em, modifier = Modifier.padding(start = 5.dp))
					}
				}
			}

			for (controllerID in controllerIDs) {
				RenderInnerRow(list.createConnectionToElement(controllerID, getElementView()))
			}

			if (bottomButtons.isNotEmpty()) {
				Row(modifier = Modifier.padding(top = 10.dp).background(Color.LightGray).fillMaxWidth()) {
					for (button in bottomButtons) button(this)
				}
			}
		}
	}
}
