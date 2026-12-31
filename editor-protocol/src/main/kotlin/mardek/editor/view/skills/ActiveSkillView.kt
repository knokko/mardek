package mardek.editor.view.skills

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.skill.ActiveSkill
import mardek.content.skill.SkillDamage
import mardek.content.stats.Element
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.StatModifierRangeView

object ActiveSkillView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(ActiveSkill::class.java)
	)
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(ActiveSkill::class.java)
	)
	val mainList: BitStructListConnectionView<ActiveSkill>
	val flatList: BitStructListConnectionView<ActiveSkill>
	val damageView = BitStructConnectionView(
		1, BITSER.getProtocol(SkillDamage::class.java)
	)

	val operationAdd: BitStructListOperation<ActiveSkill>
	val operationToggleDamage: BitStructOperation

	init {
		damageView.markAllSimpleFields(true, true)
		damageView.markStructListField(
			null, "bonusAgainstElements",
			listOf(ElementalDamageBonusView.list), true,
		)
		damageView.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markChildStructField(
			null, "damage",
			listOf(damageView), false,
		)
		full.markStructListField(
			null, "statModifiers",
			listOf(StatModifierRangeView.list), true,
		)
		full.markStructListField(
			null, "addStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		full.markStructListField(
			null, "removeStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		full.markStructReferenceField(
			null, "particleEffect",
			listOf(ParticleView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "damageSound",
			listOf(SoundEffectView.nameOnlyReference), true, true,
		)
		operationToggleDamage = full.addOperation()
		full.finishRegistration()

		val flatElementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementInfo.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		flatElementInfo.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markStructField(null, "element", flatElementInfo)
		flatInfo.markSimpleField(null, "name")
		flatInfo.markSimpleField(null, "isMelee")
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatInfo)
		operationAdd = mainList.addOperation()
		mainList.addElementsView(full)
		mainList.finishRegistration()

		val nameOnlyInfo = BitFlatStructView(full.protocol)
		nameOnlyInfo.markSimpleField(null, "name")
		nameOnlyInfo.finishRegistration()

		flatList = BitStructListConnectionView(2, nameOnlyInfo)
		flatList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()
	}
}
