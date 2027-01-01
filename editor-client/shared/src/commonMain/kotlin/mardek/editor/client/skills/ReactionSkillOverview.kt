package mardek.editor.client.skills

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.skill.ReactionSkill
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.skills.ReactionSkillView

class ReactionSkillOverview(
	list: BitClientStructList<ReactionSkill>,
	context: EditorClientContext,
) : FlatStructListOverview<ReactionSkill>(list, context) {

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

		editScreens.add(EditScreen(ReactionSkillView.full, ::EditReactionSkillComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ReactionSkillView.operationAdd) {} }) { Text("Add reaction skill") }
		}
	}
}
