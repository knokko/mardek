package mardek.editor.client.battle

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.battle.Monster
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.battle.MonsterView

class MonsterOverview(
	list: BitClientStructList<Monster>,
	context: EditorClientContext,
) : FlatStructListOverview<Monster>(list, context) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp),
		) { monster, _ ->
			BitserText(monster.displayName)
		})
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(200.dp),
		) { monster, _ ->
			Row {
				ShowBcSprite(
					context.bcSpriteCoder,
					monster.element.thickSprite,
					Modifier.size(48.dp).padding(end = 10.dp),
					"Icon of ${monster.element.properName}",
				)
				androidx.compose.foundation.layout.Column(modifier = Modifier.align(Alignment.CenterVertically)) {
					BitserText(monster.element.properName)
				}
			}
		})
		columns.add(Column(
			title = "Creature type",
			modifier = Modifier.width(200.dp),
		) { monster, _ ->
			Row {
				ShowKimSprite(
					monster.type.icon,
					Modifier.size(48.dp).padding(end = 10.dp),
					"Icon of ${monster.type.name}",
				)
				androidx.compose.foundation.layout.Column(modifier = Modifier.align(Alignment.CenterVertically)) {
					BitserText(monster.type.name)
				}
			}
		})

		editScreens.add(EditScreen(MonsterView.full, ::EditMonsterComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(MonsterView.operationAdd) {} }) { Text("Add monster") }
		}
	}
}
