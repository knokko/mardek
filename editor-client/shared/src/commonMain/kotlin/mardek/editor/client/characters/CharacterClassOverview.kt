package mardek.editor.client.characters

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.characters.CharacterClass
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.characters.CharacterClassView

class CharacterClassOverview(
	list: BitClientStructList<CharacterClass>,
	context: EditorClientContext,
) : FlatStructListOverview<CharacterClass>(list, context) {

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

		editScreens.add(EditScreen(CharacterClassView.full, ::EditCharacterClassComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(CharacterClassView.operationAdd) {} }) { Text("Add class") }
		}
	}
}
