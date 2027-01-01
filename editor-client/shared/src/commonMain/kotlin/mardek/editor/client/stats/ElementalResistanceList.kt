package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.ElementalResistance
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserFloatField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalResistanceView

class ElementalResistanceList(
	list: BitClientStructList<ElementalResistance>,
	context: EditorClientContext,
) : InlineStructListOverview<ElementalResistance>(list) {

	override fun getElementView() = ElementalResistanceView.full

	init {
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(150.dp)
		) {
			BitserReferenceDropdown(
				it.getStructReferenceField(null, "element"),
				context.statsContent, null, "elements",
				ElementView.flatList, 150.dp,
			) { element -> element.properName }
		})
		columns.add(Column(
			title = "Resistance",
			modifier = Modifier.width(100.dp)
		) {
			BitserFloatField(it.getSimpleField(null, "modifier"), width = 50.dp)
		})

		addSaveButton()
		addDeleteButton(ElementalResistanceView.operationRemove)

		bottomButtons.add {
			Button(
				onClick = { list.executeOperation(ElementalResistanceView.operationAdd) {} }
			) { Text("Add resistance") }
		}
	}
}
