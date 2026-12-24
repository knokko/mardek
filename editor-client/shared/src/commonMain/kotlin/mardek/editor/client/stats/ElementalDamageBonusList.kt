package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.ElementalDamageBonus
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserFloatField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

class ElementalDamageBonusList(
	list: BitClientStructList<ElementalDamageBonus>,
	context: EditorClientContext,
) : InlineStructListOverview<ElementalDamageBonus>(list) {

	override fun getElementView() = ElementalDamageBonusView.full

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
			title = "Modifier",
			modifier = Modifier.width(100.dp)
		) {
			BitserFloatField(it.getSimpleField(null, "modifier"), width = 50.dp)
		})

		rightButtons.add(RightButton(Modifier.width(100.dp)) { bonus ->
			InlineStructsSaveButton(arrayOf(bonus))
		})
		rightButtons.add(RightButton(Modifier.width(100.dp)) { bonus ->
			Button(onClick = {
				list.executeOperation(ElementalDamageBonusView.operationRemove) {
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						bonus.controllerID, 0, Long.MAX_VALUE, it
					)
				}
			}) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete bonus")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ElementalDamageBonusView.operationAdd) {} }) { Text("Add bonus") }
		}
	}
}
