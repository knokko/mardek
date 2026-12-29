package mardek.editor.view.skills

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.skill.ReactionSkill
import mardek.content.stats.Element
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView

object ReactionSkillView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(ReactionSkill::class.java)
	)
	val mainList: BitStructListConnectionView<ReactionSkill>
	val flatList: BitStructListConnectionView<ReactionSkill>

	val operationAdd: BitStructListOperation<ReactionSkill>

	init {
		full.markAllSimpleFields(true, true)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "skillClass",
			listOf(SkillClassView.nameOnlyReference), true, true,
		)
		full.markStructListField(
			null, "elementalBonuses",
			listOf(ElementalDamageBonusView.list), true,
		)
		full.markStructListField(
			null, "addStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		full.markStructListField(
			null, "removeStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		full.markStructListField(
			null, "effectiveAgainst",
			listOf(CreatureTypeBonusView.list), true,
		)
		full.finishRegistration()

		val flatElementIcon = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementIcon.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		flatElementIcon.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markStructField(null, "element", flatElementIcon)
		flatInfo.markSimpleField(null, "type")
		flatInfo.markSimpleField(null, "name")
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		val nameOnlyInfo = BitFlatStructView(full.protocol)
		nameOnlyInfo.markSimpleField(null, "name")
		nameOnlyInfo.finishRegistration()

		flatList = BitStructListConnectionView(2, nameOnlyInfo)
		flatList.finishRegistration()
	}
}
