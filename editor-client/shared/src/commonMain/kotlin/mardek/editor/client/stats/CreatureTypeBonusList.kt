package mardek.editor.client.stats

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.CreatureTypeBonus
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserFloatField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

class CreatureTypeBonusList(
	list: BitClientStructList<CreatureTypeBonus>,
	context: EditorClientContext,
) : InlineStructListOverview<CreatureTypeBonus>(list) {

	override fun getElementView() = CreatureTypeBonusView.full

	init {
		columns.add(Column(
			title = "Creature type",
			modifier = Modifier.width(150.dp)
		) {
			BitserReferenceDropdown(
				it.getStructReferenceField(null, "type"),
				context.statsContent, null, "creatureTypes",
				CreatureTypeView.flatList, 150.dp,
			) { creatureType -> creatureType.name }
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
				list.executeOperation(CreatureTypeBonusView.operationRemove) {
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						bonus.controllerID, 0, Long.MAX_VALUE, it
					)
				}
			}) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete bonus")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(CreatureTypeBonusView.operationAdd) {} }) { Text("Add bonus") }
		}
	}
}
