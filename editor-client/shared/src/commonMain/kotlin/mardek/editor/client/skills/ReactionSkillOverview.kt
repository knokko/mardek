package mardek.editor.client.skills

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
import mardek.content.skill.ReactionSkill
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.skills.ReactionSkillView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class ReactionSkillOverview(
	list: BitClientStructList<ReactionSkill>,
	private val context: EditorClientContext,
) : FlatStructListOverview<ReactionSkill>(list) {

	private lateinit var skillControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(90.dp)
		) { skill, _ -> ShowBcSprite(
			context.bcSpriteCoder,
			skill.element.thickSprite,
			Modifier.size(64.dp).padding(start = 10.dp),
			"Element sprite of ${skill.name}",
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { skill, _ -> BitserText(skill.name) })
		columns.add(Column(
			title = "Type",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { skill, _ -> BitserText(skill.type.name) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { skillControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ReactionSkillView.operationAdd) {} }) { Text("Add reaction skill") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		skillControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<ReactionSkill>, controllerIDs: LongArray) {
		val controllerToEdit = this.skillControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val skill = list.createConnectionToElement(controllerToEdit, ReactionSkillView.full)
		EditReactionSkillComponent(skill, context) { skillControllerToEdit.value = null }
	}
}
