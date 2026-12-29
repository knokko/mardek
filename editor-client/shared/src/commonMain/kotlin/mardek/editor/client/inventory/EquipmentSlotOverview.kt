package mardek.editor.client.inventory

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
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
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class EquipmentSlotOverview(
	list: BitClientStructList<EquipmentSlot>,
	private val context: EditorClientContext,
	private val goBack: () -> Unit,
) : FlatStructListOverview<EquipmentSlot>(list) {

	private lateinit var slotControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp)
		) { slot, _ -> BitserText(slot.displayName) })
		columns.add(Column(
			title = "Can be empty",
			modifier = Modifier.width(150.dp),
		) { slot, _ -> BitserBoolean(slot.canBeEmpty) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { slotControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})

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

	@Composable
	override fun initializeState() {
		super.initializeState()
		slotControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<EquipmentSlot>, controllerIDs: LongArray) {
		val controllerToEdit = this.slotControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val slot = list.createConnectionToElement(controllerToEdit, EquipmentSlotView.full)
		EditEquipmentSlotComponent(slot, context) { slotControllerToEdit.value = null }
	}
}
