package mardek.editor.view.characters

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.characters.CharacterClass
import mardek.content.skill.SkillClass
import mardek.editor.view.inventory.EquipmentSlotView
import mardek.editor.view.skills.SkillClassView
import mardek.editor.view.sprite.KimSpriteView

object CharacterClassView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(CharacterClass::class.java))
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(CharacterClass::class.java)
	)
	val mainList: BitStructListConnectionView<CharacterClass>
	val flatList: BitStructListConnectionView<CharacterClass>

	val operationAdd: BitStructListOperation<CharacterClass>

	init {
		nameOnlyReference.markSimpleField(null, "displayName", true, true)
		nameOnlyReference.finishRegistration()

		full.markSimpleField(null, "displayName", true, true)
		full.markStructReferenceField(
			null, "skillClass",
			listOf(SkillClassView.nameOnlyReference), true, true,
		)
		full.markStructListField(
			null, "equipmentSlots",
			listOf(EquipmentSlotView.list), true,
		)
		full.finishRegistration()

		val flatSkillClass = BitFlatStructView(BITSER.getProtocol(SkillClass::class.java))
		flatSkillClass.markSimpleField(null, "name")
		flatSkillClass.markStructField(null, "icon", KimSpriteView.fullFlat)
		flatSkillClass.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markSimpleField(null, "displayName")
		flatInfo.markStructField(null, "skillClass", flatSkillClass)
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView<CharacterClass>(1, flatInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		val flatName = BitFlatStructView(flatInfo.protocol)
		flatName.markSimpleField(null, "displayName")
		flatName.finishRegistration()

		flatList = BitStructListConnectionView<CharacterClass>(2, flatName)
		flatList.addElementsView(nameOnlyReference)
		flatList.finishRegistration()
	}
}
