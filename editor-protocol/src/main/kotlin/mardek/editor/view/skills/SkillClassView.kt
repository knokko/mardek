package mardek.editor.view.skills

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.skill.SkillClass
import mardek.editor.view.sprite.KimSpriteView

object SkillClassView {

	val flatList: BitStructListConnectionView<SkillClass>
	val full = BitStructConnectionView(1, BITSER.getProtocol(SkillClass::class.java))
	val actionsOnly = BitStructConnectionView(2, BITSER.getProtocol(SkillClass::class.java))
	val mainList: BitStructListConnectionView<SkillClass>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(SkillClass::class.java)
	)

	val operationAdd: BitStructListOperation<SkillClass>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(SkillClass::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<SkillClass>(2, nameOnly)
		flatList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()

		full.markSimpleField(null, "name", true, true)
		full.markSimpleField(null, "description", true, true)
		full.markStructFieldAsFlat(null, "icon", true, true)
		full.markStructListField(
			null, "actions",
			listOf(ActiveSkillView.mainList), true,
		)
		full.finishRegistration()

		actionsOnly.markStructListField(
			null, "actions",
			listOf(ActiveSkillView.flatList), true,
		)
		actionsOnly.finishRegistration()

		val flatClassInfo = BitFlatStructView(BITSER.getProtocol(SkillClass::class.java))
		flatClassInfo.markStructField(null, "icon", KimSpriteView.fullFlat)
		flatClassInfo.markSimpleField(null, "name")
		flatClassInfo.finishRegistration()

		mainList = BitStructListConnectionView<SkillClass>(1, flatClassInfo)
		mainList.addElementsView(full)
		mainList.addElementsView(actionsOnly)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()
	}
}
