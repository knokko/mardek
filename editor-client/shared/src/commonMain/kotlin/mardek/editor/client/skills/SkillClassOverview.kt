package mardek.editor.client.skills

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.skill.SkillClass
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.skills.SkillClassView

class SkillClassOverview(
	list: BitClientStructList<SkillClass>,
	context: EditorClientContext,
) : FlatStructListOverview<SkillClass>(list, context) {

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(90.dp),
		) { skillClass, _ -> ShowKimSprite(
			skillClass.icon, Modifier.size(64.dp).padding(start = 10.dp), "Icon of ${skillClass.name}"
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { skillClass, _ -> BitserText(skillClass.name) })

		editScreens.add(EditScreen(SkillClassView.full, ::EditSkillClassComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(SkillClassView.operationAdd) {} }) { Text("Add skill class") }
		}
	}
}
