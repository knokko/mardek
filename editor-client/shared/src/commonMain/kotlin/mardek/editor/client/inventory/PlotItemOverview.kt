package mardek.editor.client.inventory

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.inventory.PlotItem
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.inventory.PlotItemView

class PlotItemOverview(
	list: BitClientStructList<PlotItem>,
	context: EditorClientContext,
) : FlatStructListOverview<PlotItem>(list, context) {

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(90.dp)
		) { plotItem, _ -> ShowKimSprite(
			plotItem.sprite, Modifier.size(64.dp).padding(start = 10.dp), "Sprite of ${plotItem.displayName}"
		) })
		columns.add(Column(
			title = "Display name",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { plotItem, _ -> BitserText(plotItem.displayName) })
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(200.dp),
		) { plotItem, _ ->
			Row {
				val element = plotItem.element
				if (element != null) {
					ShowBcSprite(
						context.bcSpriteCoder,
						element.thickSprite,
						Modifier.size(48.dp).padding(end = 10.dp),
						"Icon of ${element.properName}",
					)
					androidx.compose.foundation.layout.Column(modifier = Modifier.align(Alignment.CenterVertically)) {
						BitserText(element.properName)
					}
				}
			}
		})

		editScreens.add(EditScreen(PlotItemView.full, ::EditPlotItemComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(PlotItemView.operationAdd) {} }) { Text("Add plot item") }
		}
	}
}
