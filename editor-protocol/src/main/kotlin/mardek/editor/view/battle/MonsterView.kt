package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.battle.Monster
import mardek.content.stats.CreatureType
import mardek.content.stats.Element
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.area.ObjectSpritesView
import mardek.editor.view.inventory.DreamstoneView
import mardek.editor.view.skills.ActiveSkillView
import mardek.editor.view.sprite.BcSpriteView
import mardek.editor.view.sprite.KimSpriteView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.ResistancesView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

object MonsterView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(Monster::class.java))
	val mainList: BitStructListConnectionView<Monster>

	val operationAdd: BitStructListOperation<Monster>

	init {
		full.markAllSimpleFields(true, true)
		full.markChildStructField(
			null, "animations",
			listOf(CombatantAnimationsView.full), true,
		)
		full.markStructReferenceField(
			null, "type",
			listOf(CreatureTypeView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		full.markStructListField(
			null, "baseStats",
			listOf(StatModifierView.list), true,
		)
		full.markStructListField(
			null, "loot",
			listOf(PotentialItemView.list), true,
		)
		full.markStructListField(
			null, "plotLoot",
			listOf(PotentialPlotItemView.list), true,
		)
		full.markReferenceCollectionField(
			null, "dreamLoot",
			listOf(DreamstoneView.referenceList), true,
		)
		for (fieldName in arrayOf("weapon", "shield","helmet", "armor", "accessory1", "accessory2")) {
			full.markChildStructField(
				null, fieldName,
				listOf(PotentialEquipmentView.full), true,
			)
		}
		full.markChildStructField(
			null, "resistances",
			listOf(ResistancesView.full), true,
		)
		full.markStructListField(
			null, "elementalShiftResistances",
			listOf(ElementalShiftResistanceEntryView.list), true,
		)
		full.markStructListField(
			null, "attackEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		full.markReferenceCollectionField(
			null, "initialEffects",
			listOf(StatusEffectView.referenceList), true,
		)
		full.markStructListField(
			null, "actions",
			listOf(ActiveSkillView.mainList), true,
		)
		full.markStructListField(
			null, "strategies",
			listOf(StrategyPoolView.list), true,
		)
		full.markStructListField(
			null, "meleeCounterAttacks",
			listOf(CounterAttackView.list), true
		)
		full.markStructListField(
			null, "rangedCounterAttacks",
			listOf(CounterAttackView.list), true
		)
		full.markStructReferenceField(
			null, "directionalTurnOrderSprite",
			listOf(DirectionalSpritesView.nameOnlyReference), true, true,
		)
		full.markStructReferenceField(
			null, "objectTurnOrderSprite",
			listOf(ObjectSpritesView.nameOnlyReference), true, true,
		)
		full.finishRegistration()

		val creatureTypeInfo = BitFlatStructView(BITSER.getProtocol(CreatureType::class.java))
		creatureTypeInfo.markSimpleField(null, "name")
		creatureTypeInfo.markStructField(null, "icon", KimSpriteView.fullFlat)
		creatureTypeInfo.finishRegistration()

		val elementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		elementInfo.markSimpleField(null, "properName")
		elementInfo.markStructField(null, "thickSprite", BcSpriteView.fullFlat)
		elementInfo.finishRegistration()

		val flatInfo = BitFlatStructView(full.protocol)
		flatInfo.markSimpleField(null, "displayName")
		flatInfo.markStructField(null, "type", creatureTypeInfo)
		flatInfo.markStructField(null, "element", elementInfo)
		flatInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()
	}
}
