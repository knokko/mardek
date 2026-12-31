package mardek.editor.view.inventory

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.ConsumableDamage
import mardek.content.inventory.ConsumableProperties
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.GemProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.inventory.WeaponProperties
import mardek.content.stats.Element
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.characters.PlayableCharacterView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.skills.SkillsContentView
import mardek.editor.view.sprite.KimSpriteView
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.ResistancesView
import mardek.editor.view.stats.StatModifierRangeView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

object ItemView {

	val fullItem = BitStructConnectionView(1, BITSER.getProtocol(Item::class.java))
	val weapon = BitStructConnectionView(
		1, BITSER.getProtocol(WeaponProperties::class.java)
	)
	val gem = BitStructConnectionView(
		1, BITSER.getProtocol(GemProperties::class.java)
	)
	val equipment = BitStructConnectionView(
		1, BITSER.getProtocol(EquipmentProperties::class.java)
	)
	val consumableDamage = BitStructConnectionView(
		1, BITSER.getProtocol(ConsumableDamage::class.java)
	)
	val consumable = BitStructConnectionView(
		1, BITSER.getProtocol(ConsumableProperties::class.java)
	)
	val nameOnlyReference = BitStructConnectionView(1, fullItem.protocol)
	val mainList: BitStructListConnectionView<Item>
	val flatList: BitStructListConnectionView<Item>

	val operationAddSimpleItem: BitStructListOperation<Item>
	val operationAddWeapon: BitStructListOperation<Item>
	val operationAddArmor: BitStructListOperation<Item>
	val operationAddGem: BitStructListOperation<Item>
	val operationAddPotion: BitStructListOperation<Item>
	val operationAddGrenade: BitStructListOperation<Item>

	init {
		consumableDamage.markAllSimpleFields(true, true)
		consumableDamage.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true
		)
		consumableDamage.finishRegistration()

		consumable.markAllSimpleFields(true, true)
		consumable.markStructListField(
			null, "statModifiers",
			listOf(StatModifierRangeView.list), true,
		)
		consumable.markStructListField(
			null, "addStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		consumable.markStructListField(
			null, "removeStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		consumable.markChildStructField(
			null, "damage",
			listOf(consumableDamage), true,
		)
		consumable.markStructReferenceField(
			null, "particleEffect",
			listOf(ParticleView.nameOnlyReference), true, true,
		)
		consumable.finishRegistration()

		weapon.markAllSimpleFields(true, true)
		weapon.markStructListField(
			null, "effectiveAgainstElements",
			listOf(ElementalDamageBonusView.list), true,
		)
		weapon.markStructListField(
			null, "effectiveAgainstCreatureTypes",
			listOf(CreatureTypeBonusView.list), true,
		)
		weapon.markStructListField(
			null, "addEffects",
			listOf(PossibleStatusEffectView.list), true
		)
		weapon.markStructReferenceField(
			null, "hitSound",
			listOf(SoundEffectView.nameOnlyReference), true, true
		)
		weapon.finishRegistration()

		gem.markAllSimpleFields(true, true)
		gem.markStructReferenceField(
			null, "particleEffect",
			listOf(ParticleView.nameOnlyReference), true, true,
		)
		gem.markStructListField(
			null, "inflictStatusEffects",
			listOf(PossibleStatusEffectView.list), true,
		)
		gem.finishRegistration()

		equipment.markAllSimpleFields(true, true)
		equipment.markReferenceCollectionField(
			null, "skills",
			listOf(SkillsContentView.combinedSkillsList), true,
		)
		equipment.markStructListField(
			null, "stats",
			listOf(StatModifierView.list), true,
		)
		equipment.markStructListField(
			null, "elementalBonuses",
			listOf(ElementalDamageBonusView.list), true,
		)
		equipment.markChildStructField(
			null, "resistances",
			listOf(ResistancesView.full), true,
		)
		equipment.markReferenceCollectionField(
			null, "autoEffects",
			listOf(StatusEffectView.referenceList), true,
		)
		equipment.markStructReferenceField(
			null, "onlyUser",
			listOf(PlayableCharacterView.nameOnlyReference), true, true,
		)
		equipment.markChildStructField(
			null, "gem",
			listOf(gem), true,
		)
		equipment.markChildStructField(
			null, "weapon", listOf(weapon), true
		)
		equipment.finishRegistration()

		fullItem.markAllSimpleFields(true, true)
		fullItem.markStructFieldAsFlat(null, "sprite", true, true)
		fullItem.markStructReferenceField(
			null, "type",
			listOf(ItemTypeView.nameOnlyReference), true, true
		)
		fullItem.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true
		)
		fullItem.markChildStructField(
			null, "equipment", listOf(equipment), true
		)
		fullItem.markChildStructField(
			null, "consumable", listOf(consumable), true
		)
		fullItem.finishRegistration()

		val flatTypeInfo = BitFlatStructView(BITSER.getProtocol(ItemType::class.java))
		flatTypeInfo.markSimpleField(null, "displayName")
		flatTypeInfo.finishRegistration()

		val flatElementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementInfo.markSimpleField(null, "properName")
		flatElementInfo.finishRegistration()

		val flatItemInfo = BitFlatStructView(fullItem.protocol)
		flatItemInfo.markStructField(null, "sprite", KimSpriteView.fullFlat)
		flatItemInfo.markSimpleField(null, "displayName")
		flatItemInfo.markStructField(null, "type", flatTypeInfo)
		flatItemInfo.markStructField(null, "element", flatElementInfo)
		flatItemInfo.markSimpleField(null, "cost")
		flatItemInfo.finishRegistration()

		mainList = BitStructListConnectionView(1, flatItemInfo)
		mainList.addElementsView(fullItem)
		operationAddSimpleItem = mainList.addOperation()
		operationAddWeapon = mainList.addOperation()
		operationAddArmor = mainList.addOperation()
		operationAddGem = mainList.addOperation()
		operationAddPotion = mainList.addOperation()
		operationAddGrenade = mainList.addOperation()
		mainList.finishRegistration()

		val flatNameOnly = BitFlatStructView(fullItem.protocol)
		flatNameOnly.markSimpleField(null, "displayName")
		flatNameOnly.finishRegistration()

		flatList = BitStructListConnectionView(2, flatNameOnly)
		flatList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
