package mardek.editor.client.inventory

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import kotlinx.coroutines.launch
import mardek.content.inventory.EquipmentSlot
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserBoolean
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.tracking.TrackNestedStructListElements
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.inventory.EquipmentSlotView

class EquipmentSlotOverview(
	list: BitClientStructList<EquipmentSlot>,
	context: EditorClientContext,
	private val goBack: () -> Unit,
) : FlatStructListOverview<EquipmentSlot>(list, context) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp)
		) { slot, _ -> BitserText(slot.displayName) })
		columns.add(Column(
			title = "Can be empty",
			modifier = Modifier.width(150.dp),
		) { slot, _ -> BitserBoolean(slot.canBeEmpty) })

		editScreens.add(EditScreen(EquipmentSlotView.full, ::EditEquipmentSlotComponent))

		bottomButtons.add {
			Button(onClick = goBack) { Text("Back") }
		}
		bottomButtons.add {
			val mutateScope = rememberCoroutineScope()
			var controllerIDs by remember { mutableStateOf<LongArray?>(null) }
			val finalControllerIDs = controllerIDs

			Button(
				onClick = { list.executeOperation(EquipmentSlotView.operationAdd) {} },
				enabled = finalControllerIDs != null && finalControllerIDs.size < 6,
			) { Text("Add slot") }

			TrackNestedStructListElements(list) { newControllerIDs ->
				mutateScope.launch { controllerIDs = newControllerIDs }
			}
		}
	}
}
