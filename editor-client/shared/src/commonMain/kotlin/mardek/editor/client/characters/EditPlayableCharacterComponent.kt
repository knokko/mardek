package mardek.editor.client.characters

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.CoroutineScope
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.stats.StatModifierList
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.battle.AnimationMatrixView
import mardek.editor.view.battle.CombatantAnimationsView
import mardek.editor.view.battle.CombatantSkeletonView
import mardek.editor.view.characters.CharacterClassView
import mardek.editor.view.portrait.PortraitInfoView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatModifierView

@Composable
fun EditPlayableCharacterComponent(player: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	val mutateScope = rememberCoroutineScope()

	var animations by remember { mutableStateOf<BitClientStruct?>(null) }
	var animationMatrix by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Player info")
				EditComponents.TextFieldRow(player, "name", "Name", 150.dp)
				EditComponents.ReferenceDropdownRow(
					player, "areaSprites", "Area sprites", 150.dp,
					context.areaContent, "characterSprites",
					DirectionalSpritesView.flatList,
				) { it.name }
				EditComponents.ReferenceDropdownRow(
					player, "creatureType", "Creature type", 150.dp,
					context.statsContent, "creatureTypes",
					CreatureTypeView.flatList,
				) { it.name }

				EditComponents.HeaderRow("Combat")
				EditComponents.ReferenceDropdownRow(
					player, "element", "Element", 150.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				EditComponents.ReferenceDropdownRow(
					player, "characterClass", "Class", 150.dp,
					context.statsContent, "classes", CharacterClassView.flatList,
				) { it.displayName }
				EditComponents.InlineStructList(
					player, "baseStats", "Default stats", 500.dp,
					StatModifierView.list, ::StatModifierList,
				)

				EditComponents.HeaderRow("Animations")
				EditComponents.ReferenceDropdownRow(
					player, "portraitInfo", "Portrait", 150.dp,
					context.portraitsContent, "info", PortraitInfoView.list,
				) { it.flashName }
				animations?.let {
					CombatantAnimationsComponent(it, mutateScope, context) {
						newMatrix -> animationMatrix = newMatrix
					}
				}
				animationMatrix?.let { AnimationMatrixComponent(it) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(player, animations, animationMatrix), goBack) }
	}

	TrackStruct(player)
	ChildStruct(
		mutateScope, player,
		null, "animations", CombatantAnimationsView.full
	) { animations = it }
}

@Composable
private fun CombatantAnimationsComponent(
	animations: BitClientStruct, mutateScope: CoroutineScope,
	context: EditorClientContext, setMatrix: (BitClientStruct?) -> Unit,
) {
	EditComponents.ReferenceDropdownRow(
		animations, "skeleton", "Animation skeleton", 75.dp,
		context.battleContent, "skeletons", CombatantSkeletonView.list,
	) { it.defineSpriteID.toString() }
	EditComponents.TextFieldRow(animations, "skin", "Animation skin", 150.dp)

	ChildStruct(
		mutateScope, animations, null, "rootMatrix",
		AnimationMatrixView.full, setMatrix,
	)
}

@Composable
private fun AnimationMatrixComponent(matrix: BitClientStruct) {
	EditComponents.HeaderRow("Animation matrix")
	EditComponents.FloatFieldRow(matrix, "translateX", "Translation X", 100.dp)
	EditComponents.FloatFieldRow(matrix, "translateY", "Translation Y", 100.dp)
	EditComponents.FloatFieldRow(matrix, "rotateSkew0", "Rotation Skew 0", 100.dp)
	EditComponents.FloatFieldRow(matrix, "rotateSkew1", "Rotation Skew 1", 100.dp)
	EditComponents.FloatFieldRow(matrix, "scaleX", "Scale X", 100.dp)
	EditComponents.FloatFieldRow(matrix, "scaleY", "Scale Y", 100.dp)
}
