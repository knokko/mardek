package mardek.editor.client.characters

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class PlayableCharacterOverview(
	list: BitClientStructList<PlayableCharacter>,
	private val context: EditorClientContext,
) : FlatStructListOverview<PlayableCharacter>(list) {

	private lateinit var characterControllerToEdit: MutableState<Long?>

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

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { characterControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		characterControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<PlayableCharacter>, controllerIDs: LongArray) {
		val controllerToEdit = this.characterControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val player = list.createConnectionToElement(controllerToEdit, PlayableCharacterView.full)
		EditPlayableCharacterComponent(player, context) { characterControllerToEdit.value = null }
	}
}
