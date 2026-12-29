package mardek.editor.client.portrait

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.portrait.PortraitInfo
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.portrait.PortraitInfoView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class PortraitInfoOverview(
	list: BitClientStructList<PortraitInfo>,
	private val context: EditorClientContext,
) : FlatStructListOverview<PortraitInfo>(list) {

	private lateinit var portraitControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 10.dp),
		) { info, _ -> BitserText(info.flashName) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { portraitControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(PortraitInfoView.operationAdd) {} }) { Text("Add portrait") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		portraitControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<PortraitInfo>, controllerIDs: LongArray) {
		val controllerToEdit = this.portraitControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val info = list.createConnectionToElement(controllerToEdit, PortraitInfoView.full)
		EditPortraitInfoComponent(info, context) { portraitControllerToEdit.value = null }
	}
}
