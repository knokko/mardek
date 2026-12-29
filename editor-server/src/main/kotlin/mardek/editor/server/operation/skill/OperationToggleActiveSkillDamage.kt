package mardek.editor.server.operation.skill

import mardek.content.skill.ActiveSkill
import mardek.content.skill.SkillDamage
import mardek.content.skill.SkillSpiritModifier
import mardek.editor.server.operation.OperationToggleOptionalStructField
import mardek.editor.view.skills.ActiveSkillView

class OperationToggleActiveSkillDamage : OperationToggleOptionalStructField<ActiveSkill>(
	ActiveSkillView.damageView,
	ActiveSkill::class.java,
	"damage",
) {
	override fun createChildStruct(parentStruct: ActiveSkill) = SkillDamage(
		flatAttackValue = 0,
		weaponModifier = 0f,
		levelModifier = 0f,
		splitDamage = true,
		ignoresDefense = false,
		ignoresShield = false,
		spiritModifier = SkillSpiritModifier.None,
		bonusAgainstElements = ArrayList(0),
		moneyModifier = 0f,
		gemModifier = 0f,
		lostHealthModifier = 0f,
		statusEffectModifier = 0f,
		killCountModifier = 0f,
		hardcodedDamage = 0,
		remainingTargetHpModifier = 0f,
		potionModifier = 0f,
		crescendoModifier = 0f,
		critChance = null,
		healthDrain = 0f,
	)
}
