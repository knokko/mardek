package mardek.editor.client.stats

import androidx.compose.foundation.layout.Column as ComposeColumn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.PossibleStatusEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.StatusEffectView

class PossibleStatusEffectList(
	list: BitClientStructList<PossibleStatusEffect>,
	context: EditorClientContext,
) : InlineStructListOverview<PossibleStatusEffect>(list) {

	override fun getElementView() = PossibleStatusEffectView.full

	init {
		columns.add(Column(
			title = "Status effect",
			modifier = Modifier.width(150.dp)
		) {
			BitserReferenceDropdown(
				it.getStructReferenceField(null, "effect"),
				context.statsContent, null, "statusEffects",
				StatusEffectView.flatList, 150.dp,
			) { effect -> effect.name }
		})
		columns.add(Column(
			title = "Chance",
			modifier = Modifier.width(100.dp)
		) {
			Row {
				BitserIntField(it.getSimpleField(null, "chance"), width = 50.dp)
				ComposeColumn(modifier = Modifier.align(Alignment.CenterVertically)) {
					Text("%", fontSize = 1.05.em)
				}
			}
		})

		addSaveButton()
		addDeleteButton(PossibleStatusEffectView.operationRemove)

		bottomButtons.add {
			Button(
				onClick = { list.executeOperation(PossibleStatusEffectView.operationAdd) {} }
			) { Text("Add possible effect") }
		}
	}
}
