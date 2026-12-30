package mardek.editor.client.inventory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.CoroutineScope
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.skills.AllSkillsList
import mardek.editor.client.stats.CreatureTypeBonusList
import mardek.editor.client.stats.EditResistancesComponent
import mardek.editor.client.stats.ElementalDamageBonusList
import mardek.editor.client.stats.PossibleStatusEffectList
import mardek.editor.client.stats.StatModifierList
import mardek.editor.client.stats.StatModifierRangeList
import mardek.editor.client.stats.StatusEffectList
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.characters.PlayableCharacterView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.skills.SkillsContentView
import mardek.editor.view.stats.CreatureTypeBonusView
import mardek.editor.view.stats.ElementalDamageBonusView
import mardek.editor.view.stats.PossibleStatusEffectView
import mardek.editor.view.stats.StatModifierRangeView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

@Composable
fun EditItemComponent(item: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val mutateScope = rememberCoroutineScope()
	val scrollState = rememberScrollState()
	var equipment by remember { mutableStateOf<BitClientStruct?>(null) }
	var gem by remember { mutableStateOf<BitClientStruct?>(null) }
	var weapon by remember { mutableStateOf<BitClientStruct?>(null) }
	var consumable by remember { mutableStateOf<BitClientStruct?>(null) }
	var consumableDamage by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("General properties")
				EditComponents.KimSpriteRow(item, "sprite", "Sprite")
				EditComponents.TextFieldRow(item, "displayName", "Display name", 200.dp)
				EditComponents.TextAreaRows(item, "description", "Description", 900.dp, 100.dp)
				EditComponents.IntFieldRow(item, "cost", "Cost (price)", 100.dp, "gold")
				EditComponents.ReferenceDropdownRow(
					item, "type", "Type", 200.dp,
					context.itemsContent, "itemTypes", ItemTypeView.flatList,
				) { it.displayName }
				EditComponents.ReferenceDropdownRow(
					item, "element", "Element", 100.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				equipment?.let { EquipmentPropertiesComponent(
					it, mutateScope, context,
					setGem = { newGem -> gem = newGem },
					setWeapon = { newWeapon -> weapon = newWeapon },
				) }
				weapon?.let { WeaponPropertiesComponent(it, context) }
				gem?.let { GemPropertiesComponent(it, context) }
				consumable?.let { ConsumablePropertiesComponent(it, mutateScope, context) {
					newDamage -> consumableDamage = newDamage }
				}
				consumableDamage?.let { ConsumableDamageComponent(it, context.statsContent) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(
			item, equipment, gem, weapon, consumable, consumableDamage
		), goBack) }
	}

	TrackStruct(item)
	ChildStruct(mutateScope, item, null, "equipment", ItemView.equipment) { equipment = it }
	ChildStruct(mutateScope, item, null, "consumable", ItemView.consumable) { consumable = it }
}

@Composable
fun EquipmentPropertiesComponent(
	equipment: BitClientStruct, mutateScope: CoroutineScope, context: EditorClientContext,
	setGem: (BitClientStruct?) -> Unit, setWeapon: (BitClientStruct?) -> Unit
) {
	EditComponents.HeaderRow("Equipment properties")

	EditComponents.InlineReferenceCollection(
		equipment, "skills", "Skills",
		550.dp, SkillsContentView.combinedSkillsList,
	) { AllSkillsList(it, context) }
	EditComponents.InlineStructList(
		equipment, "stats", "Stat modifiers", 500.dp,
		StatModifierView.list, ::StatModifierList,
	)
	EditComponents.InlineStructList(
		equipment, "elementalBonuses", "Elemental damage bonuses",
		450.dp, ElementalDamageBonusView.list,
	) { ElementalDamageBonusList(it, context) }
	EditResistancesComponent(equipment, "resistances", context)
	EditComponents.InlineReferenceCollection(
		equipment, "autoEffects", "Auto status effects",
		350.dp, StatusEffectView.referenceList,
	) { StatusEffectList(it, context) }
	EditComponents.ReferenceDropdownRow(
		equipment, "onlyUser", "Only usable by", 200.dp,
		context.content, "playableCharacters", PlayableCharacterView.flatList,
	) { it.name }
	EditComponents.IntFieldRow(
		equipment,
		"charismaticPerformanceChance",
		"Charismatic performance chance",
		50.dp,
		"%"
	)

	ChildStruct(mutateScope, equipment, null, "gem", ItemView.gem, setGem)
	ChildStruct(mutateScope, equipment, null, "weapon", ItemView.weapon, setWeapon)
}

@Composable
fun WeaponPropertiesComponent(weapon: BitClientStruct, context: EditorClientContext) {
	EditComponents.HeaderRow("Weapon properties")
	EditComponents.IntFieldRow(weapon, "hitChance", "Hit chance", 50.dp, "%")
	EditComponents.IntFieldRow(weapon, "critChance", "Critical hit chance", 50.dp, "%")
	EditComponents.FloatFieldRow(weapon, "hpDrain", "HP Drain", 50.dp, "(1.0 for BloodSword)")
	EditComponents.FloatFieldRow(weapon, "mpDrain", "MP Drain", 50.dp, "(1.0 for Emela wands)")
	EditComponents.InlineStructList(
		weapon, "effectiveAgainstElements",
		"Damage bonuses against monsters with specific elements", 450.dp,
		ElementalDamageBonusView.list,
	) { ElementalDamageBonusList(it, context) }
	EditComponents.InlineStructList(
		weapon, "effectiveAgainstCreatureTypes",
		"Damage bonuses against specific types of monsters", 450.dp,
		CreatureTypeBonusView.list,
	) { CreatureTypeBonusList(it, context) }
	EditComponents.InlineStructList(
		weapon, "addEffects",
		"Inflict status effects", 450.dp,
		PossibleStatusEffectView.list,
	) { PossibleStatusEffectList(it, context) }
	EditComponents.ReferenceDropdownRow(
		weapon, "hitSound", "Hit sound", 200.dp,
		context.audioContent, "effects", SoundEffectView.flatList
	) { it.flashName }
}

@Composable
fun GemPropertiesComponent(gem: BitClientStruct, context: EditorClientContext) {
	EditComponents.HeaderRow("Gem properties")
	EditComponents.IntFieldRow(gem, "power", "Power", 50.dp)
	EditComponents.FloatFieldRow(
		gem, "drainHp",
		"HP Drain", 50.dp, "(1.0 for Blood Opal)",
	)
	EditComponents.ReferenceDropdownRow(
		gem, "particleEffect", "Particle effect",
		200.dp, context.battleContent, "particles", ParticleView.flatList
	) { it.name }
	EditComponents.InlineStructList(
		gem, "inflictStatusEffects",
		"Inflict status effects", 450.dp,
		PossibleStatusEffectView.list,
	) { PossibleStatusEffectList(it, context) }
}

@Composable
fun ConsumablePropertiesComponent(
	consumable: BitClientStruct,
	mutateScope: CoroutineScope,
	context: EditorClientContext,
	setDamage: (BitClientStruct?) -> Unit,
) {
	EditComponents.HeaderRow("Consumable properties")
	EditComponents.ReferenceDropdownRow(
		consumable, "particleEffect", "Particle effect",
		200.dp, context.battleContent, "particles", ParticleView.flatList
	) { it.name }
	EditComponents.ColorFieldsRow(consumable, "blinkColor", "Blink color")
	EditComponents.CheckboxRow(consumable, "isFullCure", "Restore all health & mana")
	EditComponents.IntFieldRow(consumable, "restoreHealth", "Restore", 50.dp, "health")
	EditComponents.IntFieldRow(consumable, "restoreMana", "Restore", 50.dp, "mana")
	EditComponents.FloatFieldRow(
		consumable, "revive", "Revive", 50.dp,
		"(0.5 for PhoenixDown, 1.0 for PhoenixPinion)"
	)
	EditComponents.InlineStructList(
		consumable, "addStatusEffects",
		"Add status effects", 450.dp,
		PossibleStatusEffectView.list,
	) { PossibleStatusEffectList(it, context) }
	EditComponents.InlineStructList(
		consumable, "removeStatusEffects",
		"Remove status effects", 450.dp,
		PossibleStatusEffectView.list,
	) { PossibleStatusEffectList(it, context) }
	EditComponents.CheckboxRow(
		consumable, "removeNegativeStatusEffects", "Cure all negative status effects"
	)
	EditComponents.InlineStructList(
		consumable, "statModifiers", "Stat modifiers", 650.dp,
		StatModifierRangeView.list, ::StatModifierRangeList,
	)

	ChildStruct(mutateScope, consumable, null, "damage", ItemView.consumableDamage, setDamage)
}

@Composable
fun ConsumableDamageComponent(damage: BitClientStruct, statsContent: BitClientStruct) {
	EditComponents.HeaderRow("Consumable damage")
	EditComponents.IntFieldRow(damage, "power", "Power", 50.dp)
	EditComponents.IntFieldRow(damage, "spirit", "Spirit", 50.dp)
	EditComponents.ReferenceDropdownRow(
		damage, "element", "Element", 100.dp,
		statsContent, "elements", ElementView.flatList,
	) { it.properName }
}
