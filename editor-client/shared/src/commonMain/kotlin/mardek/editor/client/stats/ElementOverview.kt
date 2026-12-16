package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import mardek.content.stats.Element
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.stats.ElementView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class ElementOverview(
	list: BitClientStructList<Element>,
	private val context: EditorClientContext,
) : FlatStructListOverview<Element>(list) {

	private lateinit var elementControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(90.dp)
		) { element, _ -> ShowBcSprite(
			context.bcSpriteCoder, element.thickSprite,
			Modifier.size(64.dp).padding(start = 10.dp), "Icon of ${element.properName}",
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { element, _ -> BitserText(element.properName) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { elementControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = null)
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ElementView.operationAdd) {} }) { Text("Add new") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		elementControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<Element>, controllerIDs: LongArray) {
		val controllerToEdit = this.elementControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val element = list.createConnectionToElement(controllerToEdit, ElementView.full)
		EditElementComponent(element, context) { elementControllerToEdit.value = null }
	}
}
