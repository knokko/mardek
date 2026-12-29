package mardek.editor.view.skills

import com.github.knokko.bitser.connection.BitFlatClassView
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.skill.Skill
import mardek.content.skill.SkillsContent

object SkillsContentView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(SkillsContent::class.java)
	)
	val combinedSkillsList: BitReferenceCollectionConnectionView

	init {
		full.markStructListField(
			null, "classes",
			listOf(SkillClassView.mainList, SkillClassView.flatList), true,
		)
		full.markStructListField(
			null, "reactionSkills",
			listOf(ReactionSkillView.mainList, ReactionSkillView.flatList), true,
		)
		full.markStructListField(
			null, "passiveSkills",
			listOf(PassiveSkillView.mainList, PassiveSkillView.flatList), true,
		)
		full.finishRegistration()

		val flatSkill = BitFlatClassView(
			Skill::class.java,
			PassiveSkillView.mainList.flatView.only(),
			ReactionSkillView.mainList.flatView.only(),
			ActiveSkillView.mainList.flatView.only(),
		)

		combinedSkillsList = BitReferenceCollectionConnectionView(
			1, flatSkill, true, true,
		)
	}
}
