package mardek.editor.client.skills

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.stats.EditResistancesComponent
import mardek.editor.client.stats.StatModifierList
import mardek.editor.client.stats.StatusEffectList
import mardek.editor.view.skills.SkillClassView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

@Composable
fun EditPassiveSkillComponent(skill: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("General")
				EditComponents.TextFieldRow(skill, "name", "Name", 200.dp)
				EditComponents.TextAreaRows(
					skill, "description",
					"Description", 900.dp, 100.dp,
				)
				EditComponents.ReferenceDropdownRow(
					skill, "element", "Element", 150.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				EditComponents.IntFieldRow(
					skill, "masteryPoints",
					"Number of battles to win before the skill is mastered", 50.dp,
				)
				EditComponents.IntFieldRow(
					skill, "enablePoints",
					"Number of points needed to toggle/enable the skill", 50.dp,
				)
				EditComponents.ReferenceDropdownRow(
					skill, "skillClass", "Only usable by", 150.dp,
					context.skillsContent, "classes", SkillClassView.flatList,
				) { it.name }

				EditComponents.HeaderRow("Combat modifiers")
				EditComponents.FloatFieldRow(
					skill, "hpModifier", "HP Modifier", 50.dp,
					"(e.g. 0.2 to increase health by 20%)",
				)
				EditComponents.FloatFieldRow(
					skill, "mpModifier", "MP Modifier", 50.dp,
					"(e.g. 0.2 to increase mana by 20%)",
				)
				EditComponents.InlineStructList(
					skill, "statModifiers", "Stat modifiers",
					400.dp, StatModifierView.list, ::StatModifierList,
				)
				EditResistancesComponent(skill, "resistances", context)
				EditComponents.InlineReferenceCollection(
					skill, "autoEffects", "Auto status effects",
					350.dp, StatusEffectView.referenceList,
				) { StatusEffectList(it, context) }
				EditComponents.InlineReferenceCollection(
					skill, "sosEffects", "SOS status effects",
					350.dp, StatusEffectView.referenceList,
				) { StatusEffectList(it, context) }

				EditComponents.HeaderRow("Growth modifiers")
				EditComponents.FloatFieldRow(
					skill, "experienceModifier", "Experience modifier", 50.dp,
					"(e.g. 0.3 to increase the gained experience by 30%)",
				)
				EditComponents.FloatFieldRow(
					skill, "masteryModifier", "Mastery points modifier", 50.dp,
					"(e.g. 1 to double the gained mastery points)",
				)
				EditComponents.FloatFieldRow(
					skill, "goldModifier", "Gold modifier", 50.dp,
					"(e.g. 1 to double the gained gold from battles)",
				)
				EditComponents.FloatFieldRow(
					skill, "addLootChance", "Increase chance to loot items",
					50.dp, "%",
				)
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(skill), goBack) }
	}

	TrackStruct(skill)
}
