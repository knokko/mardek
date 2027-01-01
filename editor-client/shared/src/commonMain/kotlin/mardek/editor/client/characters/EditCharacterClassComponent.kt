package mardek.editor.client.characters

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.inventory.EquipmentSlotList
import mardek.editor.view.inventory.EquipmentSlotView
import mardek.editor.view.skills.SkillClassView

@Composable
fun EditCharacterClassComponent(characterClass: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Edit character class")
				EditComponents.TextFieldRow(characterClass, "displayName", "Name", 150.dp)
				EditComponents.ReferenceDropdownRow(
					characterClass, "skillClass", "Skill class", 200.dp,
					context.skillsContent, "classes", SkillClassView.flatList,
				) { it.name }
				EditComponents.InlineFlatStructList(
					characterClass, "equipmentSlots", "Equipment slots",
					400.dp, EquipmentSlotView.list,
				) { EquipmentSlotList(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(characterClass), goBack) }
	}

	TrackStruct(characterClass)
}
