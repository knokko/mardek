package mardek.editor.view.skills

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.skill.PassiveSkill
import mardek.content.stats.Element
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ResistancesView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

object PassiveSkillView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(PassiveSkill::class.java)
	)
	val mainList: BitStructListConnectionView<PassiveSkill>
	val flatList: BitStructListConnectionView<PassiveSkill>

	val operationAdd: BitStructListOperation<PassiveSkill>

	init {
		full.markAllSimpleFields(true, true)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markStructListField(
			null, "statModifiers",
			listOf(StatModifierView.list), true,
		)
		full.markChildStructField(
			null, "resistances",
			listOf(ResistancesView.full), true,
		)
		full.markReferenceCollectionField(
			null, "autoEffects",
			listOf(StatusEffectView.referenceList), true,
		)
		full.markReferenceCollectionField(
			null, "sosEffects",
			listOf(StatusEffectView.referenceList), true,
		)
		full.markStructReferenceField(
			null, "skillClass",
			listOf(SkillClassView.nameOnlyReference), true, true,
		)
		full.finishRegistration()

		val flatElementIcon = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementIcon.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		flatElementIcon.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markStructField(null, "element", flatElementIcon)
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
