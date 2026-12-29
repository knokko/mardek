package mardek.editor.client.skills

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.content.skill.SkillCombatRequirement
import mardek.content.skill.SkillSpiritModifier
import mardek.content.skill.SkillTargetType
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.stats.ElementalDamageBonusList
import mardek.editor.client.stats.PossibleStatusEffectList
import mardek.editor.client.stats.StatModifierRangeList
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.skills.ActiveSkillView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.StatModifierRangeView

@Composable
fun EditActiveSkillComponent(skill: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	var skillDamage by remember { mutableStateOf<BitClientStruct?>(null) }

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
				EditComponents.CheckboxRow(skill, "isPositive", "Healing/positive")

				EditComponents.HeaderRow("Casting")
				EditComponents.EnumDropdownRow(
					skill, "combatRequirement", "In or outside combat",
					SkillCombatRequirement::class.java, 150.dp,
				)
				EditComponents.CheckboxRow(skill, "isMelee", "Melee")
				EditComponents.EnumDropdownRow(
					skill, "targetType", "Target type",
					SkillTargetType::class.java, 100.dp,
				)
				EditComponents.IntFieldRow(skill, "manaCost", "Mana cost", 50.dp)
				EditComponents.IntFieldRow(skill, "accuracy", "Accuracy", 50.dp)
				EditComponents.CheckboxRow(skill, "isBreath", "Breath attack")
				EditComponents.OptionalChildStruct(
					skill, "damage", "Has damage or healing",
					ActiveSkillView.operationToggleDamage, ActiveSkillView.damageView,
					skillDamage, { skillDamage = it }
				) { EditSkillDamageComponent(it, context) }

				EditComponents.HeaderRow("Additional effects")
				EditComponents.InlineStructList(
					skill, "statModifiers", "Increase stats", 550.dp,
					StatModifierRangeView.list, ::StatModifierRangeList,
				)
				EditComponents.InlineStructList(
					skill, "addStatusEffects", "Add status effects",
					500.dp, PossibleStatusEffectView.list,
				) { PossibleStatusEffectList(it, context) }
				EditComponents.InlineStructList(
					skill, "removeStatusEffects", "Remove status effects",
					500.dp, PossibleStatusEffectView.list,
				) { PossibleStatusEffectList(it, context) }
				EditComponents.FloatFieldRow(
					skill, "revive", "Revive", 50.dp,
					"(e.g. 0.5 for Resurrect)",
				)
				EditComponents.CheckboxRow(
					skill, "changeElement",
					"Changes caster element to the element of this skill",
				)

				EditComponents.HeaderRow("Appearance")
				EditComponents.ReferenceDropdownRow(
					skill, "particleEffect", "Particle effect", 200.dp,
					context.battleContent, "particles", ParticleView.flatList,
				) { it.name }
				EditComponents.ReferenceDropdownRow(
					skill, "damageSound", "Custom damage sound", 200.dp,
					context.audioContent, "effects", SoundEffectView.flatList,
					"(leave empty to use the default weapon sound)",
				) { it.flashName }
				EditComponents.TextFieldRow(
					skill, "animation", "Custom animation", 200.dp,
					"(leave empty to use the default casting animation, which almost all skills use)"
				)
				EditComponents.IntFieldRow(
					skill, "delay", "Delay", 50.dp,
					"(I'm not quite sure what this does, but it's used by Needleflare)",
				)
				EditComponents.CheckboxRow(
					skill, "allParticleEffects",
					"(I'm not sure what it does, but it's used by e.g. Raging Inferno)",
				)
				EditComponents.CheckboxRow(
					skill, "centered",
					"(I'm not sure what it does, but it's used by e.g. Raging Inferno)",
				)
				EditComponents.CheckboxRow(
					skill, "arena",
					"(I'm not sure what it does, but it's almost always true, expect by e.g. Raging Inferno)",
				)
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(skill, skillDamage), goBack) }
	}

	TrackStruct(skill)
}

@Composable
private fun EditSkillDamageComponent(skillDamage: BitClientStruct, context: EditorClientContext) {
	EditComponents.IntFieldRow(
		skillDamage, "flatAttackValue", "Flat attack", 50.dp
	)
	EditComponents.FloatFieldRow(
		skillDamage, "weaponModifier", "Weapon damage modifier", 50.dp,
		"(e.g. 1.5 to use 1.5 times the ATK of the equipped weapon)"
	)
	EditComponents.FloatFieldRow(
		skillDamage, "levelModifier", "Level damage modifier", 50.dp,
		"(e.g. 0.5 to add (0.5 * player level) to the ATK)",
	)
	EditComponents.CheckboxRow(
		skillDamage, "splitDamage",
		"Divide damage by 2 when targeting more than 1 target",
	)
	EditComponents.CheckboxRow(skillDamage, "ignoresDefense", "Ignore (M)DEF of target")
	EditComponents.CheckboxRow(
		skillDamage, "ignoresShield", "Ignore (M.) Shield of target"
	)
	EditComponents.EnumDropdownRow(
		skillDamage, "spiritModifier", "Special spirit damage modifier",
		SkillSpiritModifier::class.java, 200.dp,
	)
	EditComponents.InlineStructList(
		skillDamage, "bonusAgainstElements", "Damage bonus against elements",
		500.dp, ElementalDamageBonusView.list,
	) { ElementalDamageBonusList(it, context) }
	EditComponents.FloatFieldRow(
		skillDamage, "moneyModifier", "Money damage modifier", 50.dp,
		"(used by Money Attack, I'm not quite sure how it works)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "gemModifier", "Gem damage modifier", 50.dp,
		"(used by Gemsplosion, I'm not quite sure what the formula is)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "lostHealthModifier", "Lost health damage modifier", 50.dp,
		"(e.g. 1.0 for Revenge Strike)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "statusEffectModifier", "Status effect damage modifier", 50.dp,
		"(used by Coup de Grade, I'm not quite sure what the formula is)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "killCountModifier", "Kill count modifier", 50.dp,
		"(used by Sinstrike, I'm not quite sure what the formula is)",
	)
	EditComponents.IntFieldRow(
		skillDamage, "hardcodedDamage", "Flat damage", 100.dp,
		"(e.g. 1000 for '1000 Needles')",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "remainingTargetHpModifier", "Remaining target hp modifier",
		50.dp, "(used by e.g. Spirit Nova)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "potionModifier", "Potion damage modifier", 50.dp,
		"(used by Potion Spray)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "crescendoModifier", "Crescendo damage modifier", 50.dp,
		"(e.g. 0.25 for Crescendo Strike)",
	)
	EditComponents.IntFieldRow(
		skillDamage, "critChance", "Critical hit chance", 50.dp,
		"% (leave blank to use the critical hit chance of the equipped weapon)",
	)
	EditComponents.FloatFieldRow(
		skillDamage, "healthDrain", "Drain HP", 50.dp,
		"(e.g. 1.0 to heal the attacker for 100% of the damage dealt)",
	)
}
