package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.Element
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.stats.ElementView

class ElementOverview(
	list: BitClientStructList<Element>,
	context: EditorClientContext,
) : FlatStructListOverview<Element>(list, context) {

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(90.dp)
		) { element, _ -> ShowBcSprite(
			context.bcSpriteCoder, element.thickSprite,
			Modifier.size(64.dp).padding(start = 10.dp), "Icon of ${element.properName}",
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { element, _ -> BitserText(element.properName) })

		editScreens.add(EditScreen(ElementView.full, ::EditElementComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ElementView.operationAdd) {} }) { Text("Add new") }
		}
	}
}
