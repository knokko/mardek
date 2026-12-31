package mardek.editor.server

import com.github.knokko.bitser.connection.BitServerOperationRegistry
import com.github.knokko.bitser.kwik.BikServer
import mardek.content.battle.CounterAttack
import mardek.content.battle.ElementalShiftResistanceEntry
import mardek.content.battle.PotentialItem
import mardek.content.battle.PotentialPlotItem
import mardek.content.battle.StrategyEntry
import mardek.content.battle.StrategyPool
import mardek.content.particle.ParticleEmitter
import mardek.content.stats.CreatureTypeBonus
import mardek.content.stats.EffectResistance
import mardek.content.stats.ElementalDamageBonus
import mardek.content.stats.ElementalResistance
import mardek.content.stats.PossibleStatusEffect
import mardek.content.stats.StatModifier
import mardek.content.stats.StatModifierRange
import mardek.editor.EDITOR_APPLICATION_PROTOCOL_NAME
import mardek.editor.server.operation.OperationRemoveElement
import mardek.editor.server.operation.inventory.OperationCreateArmor
import mardek.editor.server.operation.inventory.OperationCreateGem
import mardek.editor.server.operation.inventory.OperationCreateGrenade
import mardek.editor.view.EditorView
import mardek.editor.server.operation.inventory.OperationCreateItemType
import mardek.editor.server.operation.inventory.OperationCreatePotion
import mardek.editor.server.operation.inventory.OperationCreateSimpleItem
import mardek.editor.server.operation.inventory.OperationCreateWeapon
import mardek.editor.server.operation.OperationSyncForExport
import mardek.editor.server.operation.battle.OperationCreateCounterAttack
import mardek.editor.server.operation.area.OperationCreateDirectionalSprites
import mardek.editor.server.operation.area.OperationCreateObjectSprites
import mardek.editor.server.operation.audio.OperationCreateMusicCategory
import mardek.editor.server.operation.audio.OperationCreateMusicTrack
import mardek.editor.server.operation.audio.OperationCreateSoundEffect
import mardek.editor.server.operation.battle.OperationCreateElementalShiftResistanceEntry
import mardek.editor.server.operation.battle.OperationCreateMonster
import mardek.editor.server.operation.battle.OperationCreatePotentialItem
import mardek.editor.server.operation.battle.OperationCreatePotentialPlotItem
import mardek.editor.server.operation.battle.OperationCreateStrategyEntry
import mardek.editor.server.operation.battle.OperationCreateStrategyPool
import mardek.editor.server.operation.characters.OperationCreateCharacterClass
import mardek.editor.server.operation.inventory.OperationCreateEquipmentSlot
import mardek.editor.server.operation.inventory.OperationCreatePlotItem
import mardek.editor.server.operation.particle.OperationCreateParticle
import mardek.editor.server.operation.particle.OperationCreateParticleEmitter
import mardek.editor.server.operation.particle.OperationCreateParticleSprite
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterRadial
import mardek.editor.server.operation.particle.OperationToggleParticleInheritance
import mardek.editor.server.operation.portrait.OperationCreatePortraitInfo
import mardek.editor.server.operation.portrait.OperationTogglePortraitVoiceStyle
import mardek.editor.server.operation.skill.OperationCreateActiveSkill
import mardek.editor.server.operation.skill.OperationCreatePassiveSkill
import mardek.editor.server.operation.skill.OperationCreateReactionSkill
import mardek.editor.server.operation.skill.OperationCreateSkillClass
import mardek.editor.server.operation.skill.OperationToggleActiveSkillDamage
import mardek.editor.server.operation.stats.OperationCreateCreatureType
import mardek.editor.server.operation.stats.OperationCreateCreatureTypeBonus
import mardek.editor.server.operation.stats.OperationCreateEffectResistance
import mardek.editor.server.operation.stats.OperationCreateElement
import mardek.editor.server.operation.stats.OperationCreateElementalBonus
import mardek.editor.server.operation.stats.OperationCreateElementalResistance
import mardek.editor.server.operation.stats.OperationCreatePossibleStatusEffect
import mardek.editor.server.operation.stats.OperationCreateStatModifier
import mardek.editor.server.operation.stats.OperationCreateStatModifierRange
import mardek.editor.server.operation.stats.OperationCreateStatusEffect
import mardek.editor.server.operation.stats.OperationToggleDamagePerTurn
import mardek.editor.server.operation.stats.OperationToggleDamageWhileWalking
import mardek.editor.server.operation.stats.OperationToggleSkipTurn
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.area.ObjectSpritesView
import mardek.editor.view.audio.MusicCategoryView
import mardek.editor.view.audio.MusicTrackView
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.battle.CounterAttackView
import mardek.editor.view.battle.ElementalShiftResistanceEntryView
import mardek.editor.view.battle.MonsterView
import mardek.editor.view.battle.PotentialItemView
import mardek.editor.view.battle.PotentialPlotItemView
import mardek.editor.view.battle.StrategyEntryView
import mardek.editor.view.battle.StrategyPoolView
import mardek.editor.view.characters.CharacterClassView
import mardek.editor.view.inventory.EquipmentSlotView
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView
import mardek.editor.view.inventory.PlotItemView
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.portrait.PortraitInfoView
import mardek.editor.view.skills.ActiveSkillView
import mardek.editor.view.skills.PassiveSkillView
import mardek.editor.view.skills.ReactionSkillView
import mardek.editor.view.skills.SkillClassView
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.EffectResistanceView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.ElementalResistanceView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.StatModifierRangeView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

fun main(args: Array<String>) {
	val wrappedContent = loadContent()
	val properties = EditorServerProperties.load()
	val accounts = EditorServerAccounts.load()
	if (args.contains("do-not-save-accounts")) accounts.shouldSkipSaving = true

	val operationRegistry = BitServerOperationRegistry()
	operationRegistry.implement(EditorView.operationSyncForExport, ::OperationSyncForExport)

	operationRegistry.implement(CreatureTypeView.operationAdd, ::OperationCreateCreatureType)
	operationRegistry.implement(ElementView.operationAdd, ::OperationCreateElement)
	operationRegistry.implement(StatusEffectView.operationAdd, ::OperationCreateStatusEffect)
	operationRegistry.implement(StatusEffectView.operationToggleDamagePerTurn, ::OperationToggleDamagePerTurn)
	operationRegistry.implement(StatusEffectView.operationToggleDamageWhileWalking, ::OperationToggleDamageWhileWalking)
	operationRegistry.implement(StatusEffectView.operationToggleSkipTurn, ::OperationToggleSkipTurn)

	operationRegistry.implement(ItemTypeView.operationAdd, ::OperationCreateItemType)
	operationRegistry.implement(PlotItemView.operationAdd, ::OperationCreatePlotItem)
	operationRegistry.implement(ItemView.operationAddSimpleItem, ::OperationCreateSimpleItem)
	operationRegistry.implement(ItemView.operationAddWeapon, ::OperationCreateWeapon)
	operationRegistry.implement(ItemView.operationAddArmor, ::OperationCreateArmor)
	operationRegistry.implement(ItemView.operationAddGem, ::OperationCreateGem)
	operationRegistry.implement(ItemView.operationAddPotion, ::OperationCreatePotion)
	operationRegistry.implement(ItemView.operationAddGrenade, ::OperationCreateGrenade)
	operationRegistry.implement(StatModifierView.operationAdd, ::OperationCreateStatModifier)
	operationRegistry.implement(StatModifierView.operationRemove) { OperationRemoveElement<StatModifier>() }
	operationRegistry.implement(StatModifierRangeView.operationAdd, ::OperationCreateStatModifierRange)
	operationRegistry.implement(StatModifierRangeView.operationRemove) { OperationRemoveElement<StatModifierRange>() }
	operationRegistry.implement(ElementalDamageBonusView.operationAdd, ::OperationCreateElementalBonus)
	operationRegistry.implement(ElementalDamageBonusView.operationRemove) { OperationRemoveElement<ElementalDamageBonus>() }
	operationRegistry.implement(CreatureTypeBonusView.operationAdd, ::OperationCreateCreatureTypeBonus)
	operationRegistry.implement(CreatureTypeBonusView.operationRemove) { OperationRemoveElement<CreatureTypeBonus>() }
	operationRegistry.implement(ElementalResistanceView.operationAdd, ::OperationCreateElementalResistance)
	operationRegistry.implement(ElementalResistanceView.operationRemove) { OperationRemoveElement<ElementalResistance>() }
	operationRegistry.implement(EffectResistanceView.operationAdd, ::OperationCreateEffectResistance)
	operationRegistry.implement(EffectResistanceView.operationRemove) { OperationRemoveElement<EffectResistance>() }
	operationRegistry.implement(PossibleStatusEffectView.operationAdd, ::OperationCreatePossibleStatusEffect)
	operationRegistry.implement(PossibleStatusEffectView.operationRemove) { OperationRemoveElement<PossibleStatusEffect>() }

	operationRegistry.implement(DirectionalSpritesView.operationAdd, ::OperationCreateDirectionalSprites)
	operationRegistry.implement(ObjectSpritesView.operationAdd, ::OperationCreateObjectSprites)

	operationRegistry.implement(SkillClassView.operationAdd, ::OperationCreateSkillClass)
	operationRegistry.implement(ActiveSkillView.operationAdd, ::OperationCreateActiveSkill)
	operationRegistry.implement(ActiveSkillView.operationToggleDamage, ::OperationToggleActiveSkillDamage)
	operationRegistry.implement(ReactionSkillView.operationAdd, ::OperationCreateReactionSkill)
	operationRegistry.implement(PassiveSkillView.operationAdd, ::OperationCreatePassiveSkill)

	operationRegistry.implement(CharacterClassView.operationAdd, ::OperationCreateCharacterClass)
	operationRegistry.implement(EquipmentSlotView.operationAdd, ::OperationCreateEquipmentSlot)

	operationRegistry.implement(CounterAttackView.operationAdd, ::OperationCreateCounterAttack)
	operationRegistry.implement(CounterAttackView.operationRemove) { OperationRemoveElement<CounterAttack>() }
	operationRegistry.implement(ElementalShiftResistanceEntryView.operationAdd, ::OperationCreateElementalShiftResistanceEntry)
	operationRegistry.implement(ElementalShiftResistanceEntryView.operationRemove) { OperationRemoveElement<ElementalShiftResistanceEntry>() }
	operationRegistry.implement(MonsterView.operationAdd, ::OperationCreateMonster)
	operationRegistry.implement(PotentialItemView.operationAdd, ::OperationCreatePotentialItem)
	operationRegistry.implement(PotentialItemView.operationRemove) { OperationRemoveElement<PotentialItem>() }
	operationRegistry.implement(PotentialPlotItemView.operationAdd, ::OperationCreatePotentialPlotItem)
	operationRegistry.implement(PotentialPlotItemView.operationRemove) { OperationRemoveElement<PotentialPlotItem>() }
	operationRegistry.implement(StrategyEntryView.operationAdd, ::OperationCreateStrategyEntry)
	operationRegistry.implement(StrategyEntryView.operationRemove) { OperationRemoveElement<StrategyEntry>() }
	operationRegistry.implement(StrategyPoolView.operationAdd, ::OperationCreateStrategyPool)
	operationRegistry.implement(StrategyPoolView.operationRemove) { OperationRemoveElement<StrategyPool>() }

	operationRegistry.implement(ParticleSpriteView.operationAdd, ::OperationCreateParticleSprite)
	operationRegistry.implement(ParticleView.operationAdd, ::OperationCreateParticle)
	operationRegistry.implement(ParticleView.operationToggleInheritance, ::OperationToggleParticleInheritance)
	operationRegistry.implement(ParticleEmitterView.operationAdd, ::OperationCreateParticleEmitter)
	operationRegistry.implement(ParticleEmitterView.operationRemove) { OperationRemoveElement<ParticleEmitter>() }
	operationRegistry.implement(ParticleEmitterView.operationMakeLinear, ::OperationMakeParticleEmitterLinear)
	operationRegistry.implement(ParticleEmitterView.operationMakeRadial, ::OperationMakeParticleEmitterRadial)

	operationRegistry.implement(PortraitInfoView.operationAdd, ::OperationCreatePortraitInfo)
	operationRegistry.implement(PortraitInfoView.operationToggleVoiceStyle, ::OperationTogglePortraitVoiceStyle)

	operationRegistry.implement(MusicCategoryView.operationAdd, ::OperationCreateMusicCategory)
	operationRegistry.implement(MusicTrackView.operationAdd, ::OperationCreateMusicTrack)
	operationRegistry.implement(SoundEffectView.operationAdd, ::OperationCreateSoundEffect)

	operationRegistry.finishRegistration()

	BikServer.run(
		EditorServerProtocol(properties, accounts),
		EDITOR_APPLICATION_PROTOCOL_NAME,
		wrappedContent,
		listOf(EditorView.root),
		operationRegistry
	)

	saveContent(wrappedContent)
	accounts.save()
}
