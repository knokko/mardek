package mardek.editor.client.characters

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.inventory.EquipmentSlotOverview
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.inventory.EquipmentSlotView
import mardek.editor.view.skills.SkillClassView

@Composable
fun EditCharacterClassComponent(characterClass: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	val mutateScope = rememberCoroutineScope()

	var showEquipmentSlots by remember { mutableStateOf(false) }
	var canSave by remember { mutableStateOf(false) }

	if (showEquipmentSlots) {
		FlatStructListOverview.ComposeFromParent(
			characterClass, "equipmentSlots", EquipmentSlotView.list
		) { EquipmentSlotOverview(it, context) { showEquipmentSlots = false } }
	} else {
		Column(modifier = Modifier.fillMaxHeight()) {
			Box(modifier = Modifier.weight(1f)) {
				Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
					EditComponents.HeaderRow("Edit character class")
					EditComponents.TextFieldRow(characterClass, "displayName", "Name", 150.dp)
					EditComponents.ReferenceDropdownRow(
						characterClass, "skillClass", "Skill class", 200.dp,
						context.skillsContent, "classes", SkillClassView.flatList,
					) { it.name }
					Row {
						Button(
							onClick = { showEquipmentSlots = true },
							enabled = !canSave,
						) { Text("Equipment slots...") }
					}
				}
			}

			Row { DedicatedStructsSaveButtons(arrayOf(characterClass), goBack) }
		}
	}

	TrackStruct(characterClass)
	DisposableEffect(characterClass) {
		val subscription = characterClass.subscribeCanSave { mutateScope.launch { canSave = it } }
		onDispose { characterClass.cancelSubscription(subscription) }
	}
}
