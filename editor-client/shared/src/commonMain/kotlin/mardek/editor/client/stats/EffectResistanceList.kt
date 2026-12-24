package mardek.editor.client.stats

import androidx.compose.foundation.layout.Column as ComposeColumn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.EffectResistance
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.EffectResistanceView
import mardek.editor.view.stats.StatusEffectView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

class EffectResistanceList(
	list: BitClientStructList<EffectResistance>,
	context: EditorClientContext,
) : InlineStructListOverview<EffectResistance>(list) {

	override fun getElementView() = EffectResistanceView.full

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
			title = "Resistance",
			modifier = Modifier.width(120.dp)
		) {
			Row {
				BitserIntField(it.getSimpleField(null, "percentage"), width = 50.dp)
				ComposeColumn(modifier = Modifier.align(Alignment.CenterVertically)) {
					Text("%", fontSize = 1.05.em)
				}
			}
		})

		rightButtons.add(RightButton(Modifier.width(100.dp)) { resistance ->
			InlineStructsSaveButton(arrayOf(resistance))
		})
		rightButtons.add(RightButton(Modifier.width(100.dp)) { resistance ->
			Button(onClick = {
				list.executeOperation(EffectResistanceView.operationRemove) {
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						resistance.controllerID, 0, Long.MAX_VALUE, it
					)
				}
			}) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete resistance")
			}
		})

		bottomButtons.add {
			Button(
				onClick = { list.executeOperation(EffectResistanceView.operationAdd) {} }
			) { Text("Add resistance") }
		}
	}
}
