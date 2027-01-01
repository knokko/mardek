package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.CombatStat
import mardek.content.stats.StatModifierRange
import mardek.editor.client.component.input.BitserEnumDropdown
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.StatModifierRangeView

class StatModifierRangeList(
	list: BitClientStructList<StatModifierRange>
) : InlineStructListOverview<StatModifierRange>(list) {

	override fun getElementView() = StatModifierRangeView.full

	init {
		columns.add(Column(
			title = "Stat",
			modifier = Modifier.width(150.dp)
		) {
			BitserEnumDropdown(
				it.getSimpleField(null, "stat"),
				CombatStat::class.java,
				150.dp,
			)
		})
		columns.add(Column(
			title = "Min. amount",
			modifier = Modifier.width(150.dp)
		) {
			BitserIntField(it.getSimpleField(null, "minAdder"), width = 50.dp)
		})
		columns.add(Column(
			title = "Max. amount",
			modifier = Modifier.width(150.dp)
		) {
			BitserIntField(it.getSimpleField(null, "maxAdder"), width = 50.dp)
		})

		addSaveButton()
		addDeleteButton(StatModifierRangeView.operationRemove)

		bottomButtons.add {
			Button(onClick = { list.executeOperation(StatModifierRangeView.operationAdd) {} }) { Text("Add modifier") }
		}
	}
}
