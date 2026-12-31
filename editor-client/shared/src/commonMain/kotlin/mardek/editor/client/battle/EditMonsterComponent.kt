package mardek.editor.client.battle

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
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.stats.EditResistancesComponent
import mardek.editor.client.stats.StatModifierList
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.area.ObjectSpritesView
import mardek.editor.view.battle.CombatantAnimationsView
import mardek.editor.view.battle.ElementalShiftResistanceEntryView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatModifierView

@Composable
fun EditMonsterComponent(monster: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val mutateScope = rememberCoroutineScope()
	val scrollState = rememberScrollState()
	var animations by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("General properties")
				EditComponents.TextFieldRow(monster, "displayName", "Name", 200.dp)
				EditComponents.ReferenceDropdownRow(
					monster, "type", "Creature type", 200.dp,
					context.statsContent, "creatureTypes", CreatureTypeView.flatList,
				) { it.name }
				EditComponents.TextFieldRow(monster, "className", "Class", 200.dp)
				EditComponents.ReferenceDropdownRow(
					monster, "element", "Element", 100.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				EditComponents.ReferenceDropdownRow(
					monster, "directionalTurnOrderSprite",
					"Character turn order sprite", 200.dp, context.areaContent,
					"characterSprites", DirectionalSpritesView.flatList,
				) { it.name }
				EditComponents.ReferenceDropdownRow(
					monster, "objectTurnOrderSprite",
					"Object turn order sprite", 200.dp, context.areaContent,
					"objectSprites", ObjectSpritesView.flatList,
				) { it.flashName }

				EditComponents.HeaderRow("Stats")
				EditComponents.IntFieldRow(
					monster, "playerStatModifier",
					"HP/MP are computed using the same formula as players, multiplied by", 50.dp,
					"(this is usually 0, which means that the monster HP/MP formula is used, except for e.g. the World Saviours)",
				)
				EditComponents.IntFieldRow(
					monster, "hpPerLevel", "Extra HP per level", 50.dp,
				)
				EditComponents.IntFieldRow(
					monster, "unarmedAttackPower", "Unarmed ATK", 50.dp,
				)
				EditComponents.IntFieldRow(
					monster, "attackPerLevelNumerator",
					"ATK per level (numerator)", 50.dp,
				)
				EditComponents.IntFieldRow(
					monster, "attackPerLevelDenominator",
					"ATK per level (denominator)", 50.dp,
				)
				EditComponents.IntFieldRow(
					monster, "critChance",
					"Critical hit chance", 50.dp, "%",
				)
				EditComponents.InlineStructList(
					monster, "baseStats", "Base stats", 500.dp,
					StatModifierView.list, ::StatModifierList,
				)
				EditResistancesComponent(monster, "resistances", context)
//				EditComponents.InlineStructList(
//					monster, "elementalShiftResistances", "Elemental shift resistances",
//					500.dp, ElementalShiftResistanceEntryView.list,
//				) { ElementalShiftResistanceEntryList(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(
			monster, animations
		), goBack) }
	}

	TrackStruct(monster)
	ChildStruct(
		mutateScope, monster, null,
		"animations", CombatantAnimationsView.full
	) { animations = it }
}

