package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.CombatStat
import mardek.content.stats.StatModifier
import mardek.editor.client.component.input.BitserEnumDropdown
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.StatModifierView

class StatModifierList(list: BitClientStructList<StatModifier>) : InlineStructListOverview<StatModifier>(list) {

	override fun getElementView() = StatModifierView.full

	init {
		columns.add(Column(
			title = "Stat",
			modifier = Modifier.width(200.dp)
		) {
			BitserEnumDropdown(
				it.getSimpleField(null, "stat"),
				CombatStat::class.java,
				150.dp,
			)
		})
		columns.add(Column(
			title = "Amount",
			modifier = Modifier.width(100.dp)
		) {
			BitserIntField(it.getSimpleField(null, "adder"), width = 50.dp)
		})

		addSaveButton()
		addDeleteButton(StatModifierView.operationRemove)

		bottomButtons.add {
			Button(onClick = { list.executeOperation(StatModifierView.operationAdd) {} }) { Text("Add modifier") }
		}
	}
}
