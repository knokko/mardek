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
import mardek.content.skill.ReactionSkillType
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.stats.CreatureTypeBonusList
import mardek.editor.client.stats.ElementalDamageBonusList
import mardek.editor.client.stats.PossibleStatusEffectList
import mardek.editor.view.skills.SkillClassView
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView

@Composable
fun EditReactionSkillComponent(skill: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("General")
				EditComponents.TextFieldRow(skill, "name", "Name", 200.dp)
				EditComponents.EnumDropdownRow(
					skill, "type", "Reaction type",
					ReactionSkillType::class.java, 150.dp,
				)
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
				EditComponents.IntFieldRow(
					skill, "addFlatDamage", "Add flat damage", 50.dp,
					"(use a negative amount to reduce damage)",
				)
				EditComponents.FloatFieldRow(
					skill, "addDamageFraction", "Add damage fraction", 50.dp,
					"(e.g. use 0.25 to increase damage by 25%)",
				)
				EditComponents.IntFieldRow(
					skill, "addCritChance",
					"Increase critical hit chance", 50.dp, "%",
				)
				EditComponents.IntFieldRow(
					skill, "addAccuracy",
					"Increase accuracy", 50.dp, "%",
				)
				EditComponents.FloatFieldRow(
					skill, "drainHp", "Drain HP", 50.dp,
					"(e.g. use 0.5 to heal for 50% of the damage dealt)",
				)
				EditComponents.FloatFieldRow(
					skill, "absorbMp", "Drain MP", 50.dp,
					"(e.g. use 0.5 to regain 50% of the damage dealt as mana)",
				)
				EditComponents.InlineStructList(
					skill, "elementalBonuses", "Elemental damage bonuses/reductions",
					450.dp, ElementalDamageBonusView.list,
				) { ElementalDamageBonusList(it, context) }
				EditComponents.InlineStructList(
					skill, "addStatusEffects", "Gain status effects",
					450.dp, PossibleStatusEffectView.list,
				) { PossibleStatusEffectList(it, context) }
				EditComponents.InlineStructList(
					skill, "removeStatusEffects", "Remove status effects",
					450.dp, PossibleStatusEffectView.list,
				) { PossibleStatusEffectList(it, context) }
				EditComponents.InlineStructList(
					skill, "effectiveAgainst",
					"Effective against monsters of specific creature types",
					450.dp, CreatureTypeBonusView.list,
				) { CreatureTypeBonusList(it, context) }
				EditComponents.CheckboxRow(skill, "smitePlus", "Smite+")
				EditComponents.CheckboxRow(skill, "soulStrike", "Soul strike")
				EditComponents.CheckboxRow(skill, "survivor", "Survive on 1HP")
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(skill), goBack) }
	}

	TrackStruct(skill)
}
