package mardek.editor.view.characters

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import mardek.content.BITSER
import mardek.content.characters.CharacterClass
import mardek.content.characters.PlayableCharacter
import mardek.content.skill.SkillClass
import mardek.content.sprite.DirectionalSprites
import mardek.content.stats.Element
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.battle.CombatantAnimationsView
import mardek.editor.view.portrait.PortraitInfoView
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.sprite.KimSpriteView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatModifierView

object PlayableCharacterView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(PlayableCharacter::class.java)
	)
	val nameOnlyReference = BitStructConnectionView(2, full.protocol)

	val mainList: BitStructListConnectionView<PlayableCharacter>
	val flatList: BitStructListConnectionView<PlayableCharacter>

	init {
		full.markSimpleField(null, "name", true, true)
		full.markStructReferenceField(
			null, "characterClass",
			listOf(CharacterClassView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markStructListField(
			null, "baseStats",
			listOf(StatModifierView.list), true,
		)
		full.markStructReferenceField(
			null, "areaSprites",
			listOf(DirectionalSpritesView.nameOnlyReference), true, true
		)
		full.markChildStructField(
			null, "animations",
			listOf(CombatantAnimationsView.full), true,
		)
		full.markStructReferenceField(
			null, "creatureType",
			listOf(CreatureTypeView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "portraitInfo",
			listOf(PortraitInfoView.nameOnlyReference), true, true,
		)
		full.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, true)
		nameOnlyReference.finishRegistration()

		val flatSkillClass = BitFlatStructView(BITSER.getProtocol(SkillClass::class.java))
		flatSkillClass.markSimpleField(null, "name")
		flatSkillClass.markStructField(null, "icon", KimSpriteView.fullFlat)
		flatSkillClass.finishRegistration()

		val flatClass = BitFlatStructView(BITSER.getProtocol(CharacterClass::class.java))
		flatClass.markSimpleField(null, "displayName")
		flatClass.markStructField(null, "skillClass", flatSkillClass)
		flatClass.finishRegistration()

		val flatSprites = BitFlatStructView(BITSER.getProtocol(DirectionalSprites::class.java))
		flatSprites.markStructListField(null, "sprites", KimSpriteView.fullFlat)
		flatSprites.finishRegistration()

		val flatElement = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElement.markSimpleField(null, "properName")
		flatElement.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		flatElement.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markSimpleField(null, "name")
		flatInfo.markStructField(null, "element", flatElement)
		flatInfo.markStructField(null, "characterClass", flatClass)
		flatInfo.markStructField(null, "areaSprites", flatSprites)
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatInfo)
		mainList.addElementsView(full)
		mainList.finishRegistration()

		val flatNameOnly = BitFlatStructView(full.protocol)
		flatNameOnly.markSimpleField(null, "name")
		flatNameOnly.finishRegistration()

		flatList = BitStructListConnectionView(2, flatNameOnly)
		flatList.finishRegistration()
	}
}
