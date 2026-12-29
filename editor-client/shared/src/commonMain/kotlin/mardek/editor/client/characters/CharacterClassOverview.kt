package mardek.editor.client.characters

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
import mardek.content.characters.CharacterClass
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.characters.CharacterClassView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class CharacterClassOverview(
	list: BitClientStructList<CharacterClass>,
	private val context: EditorClientContext,
) : FlatStructListOverview<CharacterClass>(list) {

	private lateinit var classControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(90.dp),
		) { characterClass, _ -> ShowKimSprite(
			characterClass.skillClass.icon,
			Modifier.size(64.dp).padding(start = 10.dp),
			"Icon of ${characterClass.displayName}",
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { characterClass, _ -> BitserText(characterClass.displayName) })
		columns.add(Column(
			title = "Skill class",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { characterClass, _ -> BitserText(characterClass.skillClass.name) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { classControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(CharacterClassView.operationAdd) {} }) { Text("Add class") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		classControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<CharacterClass>, controllerIDs: LongArray) {
		val controllerToEdit = this.classControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val characterClass = list.createConnectionToElement(controllerToEdit, CharacterClassView.full)
		EditCharacterClassComponent(characterClass, context) { classControllerToEdit.value = null }
	}
}
