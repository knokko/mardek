package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.CombatStat
import mardek.content.stats.StatModifierRange
import mardek.editor.client.component.input.BitserEnumDropdown
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.StatModifierRangeView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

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

		rightButtons.add(RightButton(Modifier.width(100.dp)) { modifier ->
			InlineStructsSaveButton(arrayOf(modifier))
		})
		rightButtons.add(RightButton(Modifier.width(100.dp)) { modifier ->
			Button(onClick = {
				list.executeOperation(StatModifierRangeView.operationRemove) {
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						modifier.controllerID, 0, Long.MAX_VALUE, it
					)
				}
			}) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete stat modifier")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(StatModifierRangeView.operationAdd) {} }) { Text("Add modifier") }
		}
	}
}
