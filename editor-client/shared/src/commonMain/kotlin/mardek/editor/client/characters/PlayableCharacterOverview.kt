package mardek.editor.client.characters

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.characters.PlayableCharacter
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.characters.PlayableCharacterView

class PlayableCharacterOverview(
	list: BitClientStructList<PlayableCharacter>,
	context: EditorClientContext,
) : FlatStructListOverview<PlayableCharacter>(list, context) {

	init {
		columns.add(Column(
			title = "First sprite",
			modifier = Modifier.width(150.dp),
		) { player, _ -> ShowKimSprite(
			player.areaSprites.sprites[0],
			Modifier.size(64.dp).padding(5.dp),
			"Sprite of ${player.name}",
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp),
		) { player, _ -> BitserText(player.name) })
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(120.dp),
		) { player, _ ->
			ShowBcSprite(
				context.bcSpriteCoder,
				player.element.thickSprite,
				Modifier.size(64.dp).padding(5.dp),
				"Sprite of ${player.element.properName}"
			)
		})
		columns.add(Column(
			title = "Class",
			modifier = Modifier.width(250.dp),
		) { player, _ ->
			Row {
				ShowKimSprite(
					player.characterClass.skillClass.icon,
					Modifier.size(48.dp).padding(end = 10.dp),
					"Icon of ${player.characterClass.skillClass.name}",
				)
				androidx.compose.foundation.layout.Column(modifier = Modifier.align(Alignment.CenterVertically)) {
					BitserText(player.characterClass.displayName)
				}
			}
		})

		editScreens.add(EditScreen(PlayableCharacterView.full, ::EditPlayableCharacterComponent))
	}
}
