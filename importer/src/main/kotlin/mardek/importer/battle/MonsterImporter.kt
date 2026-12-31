package mardek.importer.battle

import com.github.knokko.bitser.ReferenceLazyBits
import com.jpexs.decompiler.flash.tags.*
import mardek.content.Content
import mardek.content.animation.AnimationMatrix
import mardek.content.animation.AnimationNode
import mardek.content.animation.CombatantAnimations
import mardek.content.animation.CombatantSkeleton
import mardek.content.animation.SpecialAnimationNode
import mardek.content.animation.StandaloneAnimation
import mardek.content.battle.*
import mardek.content.stats.*
import mardek.content.inventory.Dreamstone
import mardek.content.inventory.ItemsContent
import mardek.content.inventory.Item
import mardek.content.particle.EmissionWaves
import mardek.content.particle.EmitterTransform
import mardek.content.particle.LinearParticleSpawnProperties
import mardek.content.particle.ParticleDynamics
import mardek.content.particle.ParticleEmitter
import mardek.content.particle.ParticleOpacity
import mardek.content.particle.ParticleSize
import mardek.content.particle.ParticleSpawnProperties
import mardek.content.particle.ParticleSprite
import mardek.content.skill.ActiveSkill
import mardek.importer.animation.AnimationImportContext
import mardek.importer.animation.findDependencies
import mardek.importer.animation.getScript
import mardek.importer.animation.importSkinnedAnimation
import mardek.importer.area.FLASH
import mardek.importer.area.MAGIC_PARTY_POSITION_SCALE
import mardek.importer.area.importObjectSprites
import mardek.importer.area.parseFlashString
import mardek.importer.skills.SkillParseException
import mardek.importer.skills.parseActiveSkills
import mardek.importer.util.*
import org.joml.Matrix3x2f
import java.io.File
import java.lang.Integer.parseInt
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

const val OVERRIDE_BARTHOLIO_CHAPTER2 = """
mdlStats = {names:["Bartholio"],model:"bartholio",unique_sprite:"bartholio",Class:"Fighter",TYPE:"HUMAN",cElem:"LIGHT",wpnType:"GREATSWORD",armrTypes:[],baseStats:{hp:45,mp:30,STR:20,VIT:18,SPR:8,AGL:11},FAIR_STATS:2,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:18,atkGrowth:[0,0],equip:{weapon:["MythrilGreatblade"],shield:["none"],helmet:["none"],armour:["Bronze Armour"],accs:["Gauntlet"],accs2:["GreenBeads"]},resist:{ZOM:100},EXP:1000};
Techs = [{skill:"Counterattack",type:"ACT",DMG:["m",1],MP:0,accuracy:100,AP:20,MODE:"P",elem:"NONE",TT:"SINGLE",pfx:"dmgplus",sfx:"hit_2HSWORDS"},{skill:"Power Attack",type:"ACT",DMG:["m",1.5,10],MP:0,accuracy:46,AP:20,MODE:"P",elem:"NONE",TT:"SINGLE",sfx:"hit_2HSWORDS",pfx:"powerhit"},{skill:"Avengance!",type:"ACT",MP:20,accuracy:100,AP:20,stfx:{BSK:100},MODE:"M",elem:"FIRE",TT:"SINGLE",pfx:"chakra"}];
Gambits = [{command:"Counterattack",target:"ANY_PC",criteria:["random",0]},{command:"Avengance!",target:"SELF",criteria:["alone"],uses:1},{command:"Power Attack",target:"ANY_PC",criteria:["random",30]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["PhoenixDown",100]];
DetermineStats();
"""

const val OVERRIDE_BARTHOLIO_CHAPTER3 = """
mdlStats = {names:["Bartholio"],model:"bartholio",unique_sprite:"bartholio",Class:"Fighter",TYPE:"HUMAN",cElem:"LIGHT",wpnType:"GREATSWORD",armrTypes:[],baseStats:{hp:45,mp:30,STR:20,VIT:18,SPR:8,AGL:11},FAIR_STATS:4,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:18,atkGrowth:[0,0],equip:{weapon:["Starmetal Blade"],shield:["none"],helmet:["Horned Helm"],armour:["Iron Armour"],accs:["Gauntlet"],accs2:["Emerald Bangle"]},resist:{ZOM:100},EXP:1000};
Techs = [{skill:"Counterattack",type:"ACT",DMG:["m",1],MP:0,accuracy:100,AP:20,MODE:"P",elem:"NONE",TT:"SINGLE",pfx:"dmgplus",sfx:"hit_2HSWORDS"},{skill:"Power Attack",type:"ACT",DMG:["m",1.5,10],MP:0,accuracy:72,AP:20,MODE:"P",elem:"NONE",TT:"SINGLE",sfx:"hit_2HSWORDS",pfx:"powerhit"},{skill:"Avengance!",type:"ACT",MP:20,accuracy:100,AP:20,stfx:{BSK:100},MODE:"M",elem:"FIRE",TT:"SINGLE",pfx:"chakra"}];
Gambits = [{command:"Counterattack",target:"ANY_PC",criteria:["random",0]},{command:"Avengance!",target:"SELF",criteria:["alone"],uses:1},{command:"Power Attack",target:"ANY_PC",criteria:["random",30]},{command:"Attack",target:"ANY_PC",criteria:null}];
Counters = {M:null,P:[["Counterattack",100]]};
loot = [["Elixir",100]];
DetermineStats();
"""

const val OVERRIDE_VENNIE_CHAPTER2 = """
mdlStats = {names:["Vennie"],model:"vennie",unique_sprite:"vennie",Class:"Thief",TYPE:"HUMAN",cElem:"AIR",wpnType:"DAGGER",armrTypes:[],baseStats:{hp:35,mp:50,STR:12,VIT:14,SPR:10,AGL:20},FAIR_STATS:2,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:14,atkGrowth:[0,0],equip:{weapon:["Dagger"],shield:["none"],helmet:["none"],armour:["Bandit Leather"],accs:["RingOfAGL"],accs2:["AirPendant"]},resist:{ZOM:100},EXP:1000};
Techs = [{skill:"Mass Haste",type:"ACT",MP:6,accuracy:100,stfx:{HST:100},lasts:30,AP:0,MODE:"M",elem:"AIR",TT:"ALL_p",pfx:"haste",desc:"Inflicts haste."},{skill:"Potion",MODE:"I",item:"Potion",ID:-1,uses:3},{skill:"MugwortJuice",MODE:"I",item:"MugwortJuice",ID:-1,uses:3},{skill:"Eye Gouge",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{DRK:80},AP:0,MODE:"P",elem:"DARK",TT:"SINGLE",pfx:"sting_drk",desc:"Inflicts darkness."},{skill:"Viperfang",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{PSN:80},AP:0,MODE:"P",elem:"EARTH",TT:"SINGLE",pfx:"sting_psn",desc:"Inflicts darkness."},{skill:"Slumberstab",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{SLP:80},AP:0,MODE:"P",elem:"AIR",TT:"SINGLE",pfx:"sting_slp",desc:"Inflicts darkness."}];
Gambits = [{command:"Potion",target:"ANY_ALLY",criteria:["HP<",0.2],uses:3},{command:"Eye Gouge",target:"ANY_PC",criteria:["random",40]},{command:"Viperfang",target:"ANY_PC",criteria:["random",40]},{command:"Slumberstab",target:"ANY_PC",criteria:["random",70]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["Remedy",100]];
DetermineStats();
"""

const val OVERRIDE_VENNIE_CHAPTER3 = """
mdlStats = {names:["Vennie"],model:"vennie",unique_sprite:"vennie",Class:"Thief",TYPE:"HUMAN",cElem:"AIR",wpnType:"DAGGER",armrTypes:[],baseStats:{hp:35,mp:50,STR:12,VIT:14,SPR:10,AGL:20},FAIR_STATS:4,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:14,atkGrowth:[0,0],equip:{weapon:["Curved Dagger"],shield:["Rune Shield"],helmet:["Black Hat"],armour:["Bandit Leather"],accs:["Emerald Bangle"],accs2:["Snakestone"]},resist:{ZOM:100},EXP:1000};
Techs = [{skill:"Mass Haste",type:"ACT",MP:6,accuracy:100,stfx:{HST:100},lasts:30,AP:0,MODE:"M",elem:"AIR",TT:"ALL_p",pfx:"haste",desc:"Inflicts haste."},{skill:"Potion",MODE:"I",item:"Potion",ID:-1,uses:3},{skill:"MugwortJuice",MODE:"I",item:"MugwortJuice",ID:-1,uses:3},{skill:"Eye Gouge",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{DRK:80},AP:0,MODE:"P",elem:"DARK",TT:"SINGLE",pfx:"sting_drk",desc:"Inflicts darkness."},{skill:"Viperfang",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{PSN:80},AP:0,MODE:"P",elem:"EARTH",TT:"SINGLE",pfx:"sting_psn",desc:"Inflicts darkness."},{skill:"Slumberstab",type:"ACT",DMG:["m",1.3,5],MP:2,accuracy:90,stfx:{SLP:80},AP:0,MODE:"P",elem:"AIR",TT:"SINGLE",pfx:"sting_slp",desc:"Inflicts darkness."}];
Gambits = [{command:"MugwortJuice",target:"ANY_ALLY",criteria:["HP<",0.2],uses:3},{command:"Eye Gouge",target:"ANY_PC",criteria:["random",40]},{command:"Viperfang",target:"ANY_PC",criteria:["random",40]},{command:"Slumberstab",target:"ANY_PC",criteria:["random",70]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["Speedy Juice",100]];
DetermineStats();
"""

const val OVERRIDE_AALIA_CHAPTER2 = """
mdlStats = {names:["Aalia"],model:"aalia",unique_sprite:"aalia",Class:"Healer",TYPE:"HUMAN",cElem:"LIGHT",wpnType:"STAFF",armrTypes:[],baseStats:{hp:25,mp:140,STR:9,VIT:10,SPR:19,AGL:16},FAIR_STATS:2,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:10,atkGrowth:[0,0],equip:{weapon:["HeartStaff"],shield:["none"],helmet:["none"],armour:["Mage Robe"],accs:["SilverRing"],accs2:["WaterPendant"]},resist:{CNF:50,SIL:50,CRS:100,ZOM:100,BSK:100},EXP:1000};
Techs = [{skill:"Regen",type:"ACT",MP:6,AP:20,stfx:{RGN:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"regen",desc:""},{skill:"M. Shield",type:"ACT",MP:6,AP:20,stfx:{MSH:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"mshield",desc:""},{skill:"Shield",type:"ACT",MP:6,AP:20,stfx:{PSH:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"shield",desc:""},{skill:"Cure",type:"ACT",DMG:30,MP:4,AP:20,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"cure1",desc:"10+d6/L",special:{HEALING:1},menuse:1},{skill:"Cura",type:"ACT",DMG:100,MP:4,AP:20,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"cure2",desc:"10+d6/L",special:{HEALING:1},menuse:1}];
Gambits = [{command:"Cure",target:"ANY_ALLY",criteria:["HP<",0.4]},{command:"Shield",target:"ANY_ALLY",criteria:["no_status","PSH"]},{command:"M. Shield",target:"ANY_ALLY",criteria:["no_status","MSH"]},{command:"Regen",target:"ANY_ALLY",criteria:["no_status","RGN"]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["MugwortJuice",100]];
DetermineStats();
"""

const val OVERRIDE_AALIA_CHAPTER3 = """
mdlStats = {names:["Aalia"],model:"aalia",unique_sprite:"aalia",Class:"Healer",TYPE:"HUMAN",cElem:"LIGHT",wpnType:"STAFF",armrTypes:[],baseStats:{hp:25,mp:140,STR:9,VIT:10,SPR:19,AGL:16},FAIR_STATS:4,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:10,atkGrowth:[0,0],equip:{weapon:["Fire Staff"],shield:["none"],helmet:["Regal Crown"],armour:["Dark Robe"],accs:["GoldRing"],accs2:["Mind Crystal"]},resist:{CNF:50,SIL:50,CRS:100,ZOM:100,BSK:100},EXP:1000};
Techs = [{skill:"Regen",type:"ACT",MP:6,AP:20,stfx:{RGN:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"ALL_e",pfx:"regen",desc:""},{skill:"M. Shield",type:"ACT",MP:6,AP:20,stfx:{MSH:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"ALL_e",pfx:"mshield",desc:""},{skill:"Shield",type:"ACT",MP:6,AP:20,stfx:{PSH:100},lasts:10,MODE:"M",elem:"LIGHT",TT:"ALL_e",pfx:"shield",desc:""},{skill:"Cure",type:"ACT",DMG:30,MP:4,AP:20,MODE:"M",elem:"LIGHT",TT:"SINGLE",pfx:"cure1",desc:"10+d6/L",special:{HEALING:1},menuse:1},{skill:"Cura",type:"ACT",DMG:100,MP:4,AP:20,MODE:"M",elem:"LIGHT",TT:"ALL_e",pfx:"cure2",desc:"10+d6/L",special:{HEALING:1},menuse:1}];
Gambits = [{command:"Cura",target:"ALL_e",criteria:["HP<",0.6]},{command:"Shield",target:"ALL_e",criteria:["no_status","PSH"]},{command:"M. Shield",target:"ALL_e",criteria:["no_status","MSH"]},{command:"Regen",target:"ALL_e",criteria:["no_status","RGN"]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["GoldRing",100]];
DetermineStats();
"""

const val OVERRIDE_BERNARD_CHAPTER2 = """
mdlStats = {names:["Bernard"],model:"bernard",unique_sprite:"bernard",Class:"Warlock",TYPE:"HUMAN",cElem:"DARK",wpnType:"WALKINGSTICK",armrTypes:[],baseStats:{hp:20,mp:240,STR:12,VIT:8,SPR:26,AGL:13},FAIR_STATS:2,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:8,atkGrowth:[0,0],equip:{weapon:["WalkingStick"],shield:["none"],helmet:["none"],armour:["Hempen Robe"],accs:["SilverRing"],accs2:["FirePendant"]},resist:{CNF:100,SIL:100,CRS:100,ZOM:100,BSK:100},EXP:1000};
Techs = [{skill:"Heh.",type:"ACT",DMG:100,MP:0,critical:0,accuracy:100,stfx:{CRS:100},AP:0,MODE:"M",elem:"DARK",TT:"SINGLE",pfx:"darkbolt",special:{DRAIN:1},desc:"Standard elemental magic attack."},{skill:"Thunderstorm",type:"ACT",DMG:16,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"AIR",TT:"ALL_p",pfx:"thunderstorm",ALL_PFX:true,CENTRED:true,ARENA:false,desc:"Standard elemental magic attack."},{skill:"Immolate",type:"ACT",DMG:16,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"FIRE",TT:"SINGLE",pfx:"pyromagia",desc:"Standard elemental magic attack."},{skill:"Glaciate",type:"ACT",DMG:16,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"WATER",TT:"SINGLE",pfx:"frostasia",desc:"Standard elemental magic attack."}];
Gambits = [{command:"Heh.",target:"ANY_PC",criteria:["random",0]},{command:"Thunderstorm",target:"ALL_p",criteria:["random",30]},{command:"Immolate",target:"ANY_PC",criteria:["random",50]},{command:"Glaciate",target:"ANY_PC",criteria:["random",100]},{command:"Heh.",target:"ANY_PC",criteria:null}];
loot = [["SilverRing",30]];
DetermineStats();
"""

const val OVERRIDE_BERNARD_CHAPTER3 = """
mdlStats = {names:["Bernard"],model:"bernard",unique_sprite:"bernard",Class:"Warlock",TYPE:"HUMAN",cElem:"DARK",wpnType:"WALKINGSTICK",armrTypes:[],baseStats:{hp:20,mp:240,STR:12,VIT:8,SPR:26,AGL:13},FAIR_STATS:4,nAtk:5,nDef:0,nMDef:0,critical:3,hpGrowth:8,atkGrowth:[0,0],equip:{weapon:["WalkingStick"],shield:["none"],helmet:["Black Hat"],armour:["Dark Robe"],accs:["Emerald Bangle"],accs2:["Sapphire Bangle"]},resist:{CNF:100,SIL:100,CRS:100,ZOM:100,BSK:100},EXP:1000};
Techs = [{skill:"Heh.",type:"ACT",DMG:100,MP:0,critical:0,accuracy:100,stfx:{CRS:100},AP:0,MODE:"M",elem:"DARK",TT:"SINGLE",pfx:"darkbolt",special:{DRAIN:1},desc:"Standard elemental magic attack."},{skill:"Thunderstorm",type:"ACT",DMG:50,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"AIR",TT:"ALL_p",pfx:"thunderstorm",ALL_PFX:true,CENTRED:true,ARENA:false,desc:"Standard elemental magic attack."},{skill:"Immolate",type:"ACT",DMG:50,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"FIRE",TT:"SINGLE",pfx:"pyromagia",desc:"Standard elemental magic attack."},{skill:"Glaciate",type:"ACT",DMG:50,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"WATER",TT:"SINGLE",pfx:"frostasia",desc:"Standard elemental magic attack."}];
Gambits = [{command:"Heh.",target:"ANY_PC",criteria:["random",0]},{command:"Thunderstorm",target:"ALL_p",criteria:["random",30]},{command:"Immolate",target:"ANY_PC",criteria:["random",50]},{command:"Glaciate",target:"ANY_PC",criteria:["random",100]},{command:"Heh.",target:"ANY_PC",criteria:null}];
Counters = {M:null,P:[["Heh.",100]]};
loot = [["Ether of Kings",100]];
DetermineStats();
"""

const val OVERRIDE_TEMPERANCE = """
mdlStats = {names:["Temperance"],model:"temperance",sprite:"temperance",Class:"Totem",TYPE:"CONSTRUCT",wpnType:"none",cElem:"NONE",armrTypes:[],baseStats:{hp:800,mp:400,STR:20,VIT:10,SPR:10,AGL:10},nAtk:30,nDef:0,nMDef:0,critical:3,hpGrowth:0,atkGrowth:[0,0],equip:{weapon:["none"],shield:["none"],helmet:["none"],armour:["none"],accs:["none"],accs2:["none"]},resist:{FIRE:100,AIR:50,WATER:-100,PSN:100,PAR:100,CRS:100,DRK:100,NUM:100,SIL:100,SLP:100,CNF:100,ZOM:100,BSK:100,BLD:100},EXP:400};
Techs = [_root.GetMONSTER_SKILL("Rage Chord"),{skill:"Flame",type:"ACT",DMG:26,MP:6,critical:0,accuracy:100,AP:0,MODE:"M",elem:"FIRE",TT:"SINGLE",pfx:"flame1",desc:"Standard elemental magic attack."}];
Gambits = [{command:"Rage Chord",target:"ANY_PC",criteria:["random",10]},{command:"Flame",target:"ANY_PC",criteria:["random",30]},{command:"Attack",target:"ANY_PC"}];
loot = [["BetterPotion",20]];
DetermineStats();
"""

const val OVERRIDE_MOLESTOR = """
mdlStats = {names:["Molestor"],model:"Molestor",sprite:"Molestor",Class:"Demon",TYPE:"DEMON",cElem:"DARK",wpnType:"none",armrTypes:[],baseStats:{hp:3333,mp:80,STR:25,VIT:22,SPR:25,AGL:15},nAtk:30,nDef:10,nMDef:10,critical:3,hpGrowth:0,atkGrowth:[0,0],equip:{weapon:["none"],shield:["none"],helmet:["none"],armour:["none"],accs:["none"],accs2:["none"]},resist:{DARK:200,LIGHT:-100,ETHER:-50,FIG:-100,PSN:0,PAR:0,DRK:100,CNF:0,NUM:0,SIL:0,CRS:100,SLP:0,ZOM:100,BSK:10,BLD:0},EXP:1333};
Techs = [{skill:"Darkside",type:"ACT",DMG:50,MP:16,critical:0,accuracy:100,stfx:{DRK:5,CRS:5},AP:0,MODE:"M",elem:"DARK",TT:"ALL",pfx:"darkside",ALL_PFX:true,desc:"Standard elemental magic attack."},{skill:"Curse",type:"ACT",MP:2,accuracy:100,critical:0,stfx:{CRS:100},AP:0,MODE:"M",elem:"DARK",TT:"ALL_p",pfx:"curse",desc:"Magic attack."},{skill:"Dark Claw",type:"ACT",DMG:["m",1.5],MP:10,critical:10,accuracy:100,stfx:{DRK:10},AP:0,MODE:"P",elem:"DARK",TT:"SINGLE",pfx:"darkclaw",desc:"Dark attack. More powerful than normal attack."}];
Gambits = [{command:"Darkside",target:"ALL_p",criteria:["random",50]},{command:"Dark Claw",target:"ANY_PC",criteria:["random",30]},{command:"Curse",target:"ANY_PC",criteria:["random",30]},{command:"Attack",target:"ANY_PC",criteria:null}];
loot = [["Dark Essence",100]];
DetermineStats();
"""

private fun fumeRatParticleEmitter(particleSprite: ParticleSprite) = ParticleEmitter(
	transform = EmitterTransform(),
	sprite = particleSprite,
	waves = EmissionWaves(
		delay = Duration.ZERO, delayedSound = null, period = 12.seconds / 30,
		particlesPerWave = 1, numRounds = null,
	),
	spawn = ParticleSpawnProperties(
		baseX = 0f, baseY = 0f,
		shiftX = 0f,
		shiftY = 0f,
		variationX = 6f, variationY = 6f,
		shiftVariationX = 0f, shiftVariationY = 0f,
		rotation = 0f, rotationVariation = 0f, rotationMultiplier = 1f,
		linear = LinearParticleSpawnProperties(
			minVelocityX = 0f, minVelocityY = -42f,
			shiftMinVelocityX = 0f, shiftMinVelocityY = 0f,
			maxVelocityX = 0f, maxVelocityY = -42f,
			shiftMaxVelocityX = 0f, shiftMaxVelocityY = 0f,
		),
		radial = null,
	),
	dynamics = ParticleDynamics(),
	size = ParticleSize(
		baseWidth = 5f * MAGIC_PARTY_POSITION_SCALE, baseHeight = 4f * MAGIC_PARTY_POSITION_SCALE,
		shiftWidth = 0f, shiftHeight = 0f,
		minSizeMultiplier = 1f, maxSizeMultiplier = 1f,
		growX = 3f, growY = 3.5f,
		dynamicGrowX = 0f, dynamicGrowY = 0f,
	),
	opacity = ParticleOpacity(initial = 1f, grow = -0.6f, limit = null),
	lifeTime = 2.seconds,
	mirror = false,
)

internal fun importMonsters(content: Content, playerModelMapping: MutableMap<String, CombatantAnimations>?) {
	val magicScale = 4
	val battleTag = FLASH.tags.find { it.exportFileName.contains("B_MODEL") }!! as DefineSpriteTag
	val fumeratSmokeSprite = ParticleSprite(
		"FumeratSmoke", loadBc7Sprite("mardek/importer/particle/fumeratSmoke.png")
	)
	val fumeratSmokeEmitter = fumeRatParticleEmitter(fumeratSmokeSprite)
	val context = AnimationImportContext(
		shapesDirectory = File("$projectFolder/flash/all-shapes-x$magicScale"),
		particleEmitters = mapOf(Pair("FumeRatSmoke", fumeratSmokeEmitter)),
		shapeSuffix = { "x0.5" },
	)
	val importedMonsters = importSkinnedAnimation(battleTag, context)

	for (blacklisted in arrayOf("null", "humans!", "dummy", "Monsters", "Bosses", "Ether Clone", "")) {
		importedMonsters.skins.remove(blacklisted)
	}

	var skin = ""
	var rootMatrix: AnimationMatrix? = null
	for ((combatantName, rawCombatantAnimations) in importedMonsters.skins) {
		val monsterScripts = context.scriptMapping[parseInt(battleTag.uniqueId)]!![combatantName] ?: emptyList()
		val combatantNodes = rawCombatantAnimations.get().frames[0].nodes

		val animationMap = HashMap<String, ReferenceLazyBits<StandaloneAnimation>>()
		val flatNodes = mutableListOf<AnimationNode>()
		var skeleton: CombatantSkeleton? = null
		var skeletonSpriteID = -1
		for (node in combatantNodes) {
			val animation = node.animation
			if (animation != null && animation.skins.size > 1) {
				if (animationMap.isNotEmpty()) {
					throw UnsupportedOperationException("Weird combatant $combatantName")
				}

				skeleton = content.battle.skeletons.find { it.defineSpriteID == animation.defineSpriteFlashID }

				for ((animationName, animationFrames) in animation.skins) {
					val (innerSprites, innerAnimations) = findDependencies(
						animationFrames.get().frames.flatMap { it.nodes.toList() }
					)
					val (particleSprites, particleEmitters) = if (animation.defineSpriteFlashID == 3284) {
						Pair(arrayOf(fumeratSmokeSprite), arrayOf(fumeratSmokeEmitter))
					} else Pair(emptyArray(), emptyArray())
					animationMap[animationName] = ReferenceLazyBits(StandaloneAnimation(
						animationFrames.get(), innerSprites, innerAnimations,
						particleSprites, particleEmitters
					))
				}
				skeletonSpriteID = animation.defineSpriteFlashID
				skin = node.selectSkin
				rootMatrix = node.matrix ?: throw RuntimeException("Missing root matrix for $combatantName")

				val jomlMatrix = Matrix3x2f().scale(MAGIC_PARTY_POSITION_SCALE).mul(Matrix3x2f(
					rootMatrix.scaleX, rootMatrix.rotateSkew0,
					rootMatrix.rotateSkew1, rootMatrix.scaleY,
					rootMatrix.translateX, rootMatrix.translateY
				))
				rootMatrix = AnimationMatrix(
					translateX = jomlMatrix.m20,
					translateY = jomlMatrix.m21,
					rotateSkew0 = jomlMatrix.m01,
					rotateSkew1 = jomlMatrix.m10,
					scaleX = jomlMatrix.m00,
					scaleY = jomlMatrix.m11,
				)
			} else {
				flatNodes.add(node)
			}
		}

		val (innerSprites, innerAnimations) = findDependencies(flatNodes)
		for (innerSprite in innerSprites) {
			if (content.battle.animationSprites.none { it.defineShapeFlashID == innerSprite.defineShapeFlashID }) {
				content.battle.animationSprites.add(innerSprite)
			}
		}

		for (innerAnimation in innerAnimations) {
			if (content.battle.skinnedAnimations.none { it.defineSpriteFlashID == innerAnimation.defineSpriteFlashID }) {
				content.battle.skinnedAnimations.add(innerAnimation)
			}
		}

		if (skeleton == null) {
			if (animationMap.isEmpty()) {
				println("Skipping weird combatant $combatantName")
				continue
			}

			val earlyFlatNodes = flatNodes.filter {
				it.hasSpecial(SpecialAnimationNode.ElementalCastingCircle) ||
						it.hasSpecial(SpecialAnimationNode.ElementalCastingBackground)
			}
			val lateFlatNodes = flatNodes - earlyFlatNodes.toSet()
			skeleton = CombatantSkeleton(
				earlyFlatNodes.toTypedArray(), lateFlatNodes.toTypedArray(),
				animationMap, skeletonSpriteID, magicScale,
			)
			content.battle.skeletons.add(skeleton)
		}

		val animations = CombatantAnimations(skeleton, skin, rootMatrix!!)

		if (monsterScripts.isEmpty()) {
			if (playerModelMapping != null) playerModelMapping[combatantName] = animations
		} else if (monsterScripts.size == 1) {
			if (playerModelMapping != null) continue
			var monsterScript = getScript(monsterScripts[0])

			if (combatantName == "temperance") monsterScript = OVERRIDE_TEMPERANCE
			if (combatantName == "molestor") monsterScript = OVERRIDE_MOLESTOR

			fun addMonster(name: String, propertiesText: String) {
				content.battle.monsters.add(importMonsterStats(
					name = name, animations = animations, propertiesText = propertiesText, content
				))
			}

			if (combatantName == "bartholio_e") {
				addMonster("bartholioChapter2", OVERRIDE_BARTHOLIO_CHAPTER2)
				addMonster("bartholioChapter3", OVERRIDE_BARTHOLIO_CHAPTER3)
				continue
			}
			if (combatantName == "vennie_e") {
				addMonster("vennieChapter2", OVERRIDE_VENNIE_CHAPTER2)
				addMonster("vennieChapter3", OVERRIDE_VENNIE_CHAPTER3)
				continue
			}
			if (combatantName == "aalia_e") {
				addMonster("aaliaChapter2", OVERRIDE_AALIA_CHAPTER2)
				addMonster("aaliaChapter3", OVERRIDE_AALIA_CHAPTER3)
				continue
			}
			if (combatantName == "bernard_e") {
				addMonster("bernardChapter2", OVERRIDE_BERNARD_CHAPTER2)
				addMonster("bernardChapter3", OVERRIDE_BERNARD_CHAPTER3)
				continue
			}

			addMonster(combatantName, monsterScript)
		} else {
			println("Unexpected scripts for $combatantName: $monsterScripts")
		}
	}
}

private fun parsePotentialEquipment(equipmentText: String?, itemAssets: ItemsContent): PotentialEquipment {
	if (equipmentText == null) return PotentialEquipment.EMPTY
	val rawEquipmentList = parseActionScriptNestedList(equipmentText)
	if (rawEquipmentList !is ArrayList<*>) throw IllegalArgumentException("Unexpected equipment $equipmentText")

	val itemCounter = HashMap<Item?, Int>()
	for (rawEntry in rawEquipmentList) {
		val itemName = parseFlashString(rawEntry.toString(), "monster equipment entry")!!
		val item = if (itemName == "none") null else itemAssets.items.find { it.displayName == itemName }!!
		itemCounter[item] = (itemCounter[item] ?: 0) + 1
	}

	val chances = IntArray(itemCounter.size)
	val total = itemCounter.values.sum()
	for ((index, value) in itemCounter.values.withIndex()) chances[index] = 100 * value / total

	val newTotal = chances.sum()
	chances[chances.size - 1] += 100 - newTotal

	return PotentialEquipment(ArrayList(itemCounter.entries.mapIndexed { index, entry ->
		PotentialItem(entry.key, chances[index])
	}))
}

internal fun importMonsterStats(name: String, animations: CombatantAnimations, propertiesText: String, content: Content): Monster {
	val mimicry = content.skills.classes.find { it.name == "Mimicry" }!!
	val propertiesCode = parseActionScriptCode(listOf(propertiesText))
	val mdlMap = parseActionScriptObject(propertiesCode.variableAssignments["mdlStats"]!!)
	val namesList = parseActionScriptNestedList(mdlMap["names"]!!)
	if (namesList !is ArrayList<*> || namesList.size != 1) {
		throw IllegalArgumentException("Expected name list $namesList for $name")
	}
	val displayName = parseFlashString(namesList[0].toString(), "monster name")!!
	val typeName = parseFlashString(mdlMap["TYPE"]!!, "monster type")!!
	val elementName = parseFlashString(mdlMap["cElem"]!!, "monster element")!!

	val hpPerLevel = parseInt(mdlMap["hpGrowth"]!!)
	val baseStats = ArrayList<StatModifier>()
	var unarmedAttack = 0
	val rawBaseStats = parseActionScriptObject(mdlMap["baseStats"]!!)
	for ((statName, statValue) in rawBaseStats) {
		val stat = CombatStat.entries.find { it.flashName == statName }!!
		var intStatValue = parseInt(statValue)

		// The vanilla hpGrowth starts at level 1, whereas my hpPerLevel starts at level 0
		if (stat == CombatStat.MaxHealth) intStatValue -= hpPerLevel

		baseStats.add(StatModifier(stat, intStatValue))
	}

	var playerStatModifier = 0
	var rawFairStats = mdlMap["FAIR_STATS"]
	if (rawFairStats == "true") rawFairStats = "1"
	if (rawFairStats != null) playerStatModifier = parseInt(rawFairStats)

	val rawAttack = mdlMap["nAtk"]
	val rawMeleeDef = mdlMap["nDef"]
	val rawMagicDef = mdlMap["nMDef"]
	val rawEvasion = mdlMap["evasion"]
	for ((statName, statValue) in arrayOf(
		Pair("ATK", rawAttack),
		Pair("DEF", rawMeleeDef),
		Pair("MDEF", rawMagicDef),
		Pair("evasion", rawEvasion),
	)) {
		if (statValue == null) continue
		val stat = if (statName == "evasion") CombatStat.Evasion
		else CombatStat.entries.find { it.flashName == statName }!!

		if (stat == CombatStat.Attack) unarmedAttack = parseInt(statValue)
		else baseStats.add(StatModifier(stat, parseInt(statValue)))
	}

	var attackPerLevelNumerator = 0
	var attackPerLevelDenominator = 0
	val rawAttackGrowth = mdlMap["atkGrowth"]
	if (rawAttackGrowth != null) {
		val attackList = parseActionScriptNestedList(rawAttackGrowth)
		if (attackList !is ArrayList<*> || attackList.size != 2) {
			throw IllegalArgumentException("Unexpected attack growth $rawAttackGrowth")
		}
		attackPerLevelNumerator = parseInt(attackList[0].toString())
		attackPerLevelDenominator = parseInt(attackList[1].toString())
	}

	val rawLootList = parseActionScriptNestedList(propertiesCode.variableAssignments["loot"]!!)
	if (rawLootList !is ArrayList<*>) throw IllegalArgumentException("Unexpected loot $rawLootList")
	val loot = ArrayList<PotentialItem>(rawLootList.size)
	val plotLoot = ArrayList<PotentialPlotItem>(1)
	val dreamLoot = ArrayList<Dreamstone>(1)
	if (propertiesCode.variableAssignments["loot"]!!.contains(" ? ")) {
		println("Skipping annoying raw loot $rawLootList")
	} else {
		for (lootPair in rawLootList) {
			if (lootPair !is ArrayList<*> || lootPair.size < 2 || lootPair.size > 3) {
				throw IllegalArgumentException("Unexpected loot $rawLootList")
			}
			val chance = parseInt(lootPair[1].toString())
			val itemName = parseFlashString(lootPair[0].toString(), "loot item")!!
			if (itemName == "Dreamstone") {
				val index = parseInt(lootPair[2].toString())
				dreamLoot.add(content.items.dreamstones.find { it.index == index }!!)
			} else {
				val item = content.items.items.find { it.displayName == itemName }
				if (item != null) {
					val amount = if (lootPair.size == 2) 1 else parseInt(lootPair[2].toString())
					repeat(amount) { loot.add(PotentialItem(item, chance)) }
				} else {
					val plotItem = content.items.plotItems.find { it.displayName == itemName }!!
					plotLoot.add(PotentialPlotItem(plotItem, chance))
				}
			}
		}
	}

	val rawEquipmentMap = parseActionScriptObject(mdlMap["equip"]!!)

	val rawResistanceMap = parseActionScriptObject(mdlMap["resist"]!!)
	val elementalResistances = ArrayList<ElementalResistance>()
	val statusResistances = ArrayList<EffectResistance>()
	for ((source, rawResistance) in rawResistanceMap) {
		if (rawResistance == "0") continue
		val element = content.stats.elements.find { it.rawName == source }
		if (element != null) elementalResistances.add(ElementalResistance(element, parseInt(rawResistance) / 100f))
		else statusResistances.add(EffectResistance(content.stats.statusEffects.find { it.abbreviation == source }!!, parseInt(rawResistance)))
	}

	val element = content.stats.elements.find { it.rawName == elementName }!!
	val ownResistance = elementalResistances.indexOfFirst { it.element === element }
	if (ownResistance != -1) {
		val oldResistance = elementalResistances[ownResistance]
		elementalResistances[ownResistance] = ElementalResistance(element, min(2f, oldResistance.modifier + 0.2f))
	} else elementalResistances.add(ElementalResistance(element, 0.2f))
	val weakAgainst = element.weakAgainst
	if (weakAgainst != null) {
		val weakResistance = elementalResistances.indexOfFirst { it.element === weakAgainst }
		if (weakResistance != -1) {
			val oldResistance = elementalResistances[weakResistance]
			elementalResistances[weakResistance] = ElementalResistance(weakAgainst, max(-1f, oldResistance.modifier - 0.2f))
		} else elementalResistances.add(ElementalResistance(weakAgainst, -0.2f))
	}

	val attackEffects = ArrayList<PossibleStatusEffect>()
	val rawAttackEffects = mdlMap["stfx_onhit"]
	if (rawAttackEffects != null) {
		for ((effectName, chance) in parseActionScriptObject(rawAttackEffects)) {
			val effect = content.stats.statusEffects.find { it.abbreviation == effectName }!!
			attackEffects.add(PossibleStatusEffect(effect, parseInt(chance)))
		}
	}

	val initialEffects = ArrayList<StatusEffect>()
	val rawInitialEffects = mdlMap["initialSTFX"]
	if (rawInitialEffects != null) {
		val initialMap = parseActionScriptObject(rawInitialEffects)
		for ((effectName, one) in initialMap) {
			if (one != "1") throw SkillParseException("Unexpected initial effects $rawInitialEffects")
			initialEffects.add(content.stats.statusEffects.find { it.abbreviation == effectName }!!)
		}
	}

	val rawTechList = propertiesCode.variableAssignments["Techs"]!!.replace(
		Regex("_root.GetMONSTER_SKILL\\(\"[\\w, ]*\"\\)"), "{legion:true}"
	)
	val rawTechMap = parseActionScriptObjectList(rawTechList)

	val rawActionList = ArrayList<Map<String, String>>(rawTechMap.size)
	for (rawTechObject in rawTechMap) {
		if (rawTechObject.containsKey("legion") || rawTechObject["MODE"] == "\"I\"") continue
		rawActionList.add(rawTechObject)
	}

	val actions = parseActiveSkills("MonsterImporter$name", content, rawActionList, true)
	val targetMap = mutableMapOf<ActiveSkill, StrategyTarget>()
	val strategies = importMonsterStrategies(
		name, propertiesCode.variableAssignments["Gambits"]!!, actions, content, targetMap
	)
	var meleeCounterAttacks = ArrayList<CounterAttack>(0)
	var rangedCounterAttacks = ArrayList<CounterAttack>(0)
	val rawCounterAttacks = propertiesCode.variableAssignments["Counters"]
	if (rawCounterAttacks != null) {
		val counterMap = parseActionScriptObject(rawCounterAttacks)
		val rawMeleeCounters = counterMap["P"]
		if (rawMeleeCounters != null) meleeCounterAttacks = importCounterAttacks(
			rawMeleeCounters, actions, targetMap, mimicry.actions
		)
		val rawRangedCounters = counterMap["M"]
		if (rawRangedCounters != null) rangedCounterAttacks = importCounterAttacks(
			rawRangedCounters, actions, targetMap, mimicry.actions
		)
	}
	val usedActions = actions.filter {
		candidate -> strategies.any { pool -> pool.entries.any { it.skill === candidate } } ||
			meleeCounterAttacks.any { it.action === candidate } ||
			rangedCounterAttacks.any { it.action === candidate }
	}

	val rawShiftResistances = propertiesCode.variableAssignments["ShiftResistances"]
	val shiftResistances = ArrayList<ElementalShiftResistanceEntry>()
	if (rawShiftResistances != null) {
		val myMap = parseActionScriptObject(rawShiftResistances)
		for ((myRawElement, rawResistances) in myMap) {
			val myElement = content.stats.elements.find { it.rawName == myRawElement }!!
			val currentResistances = Resistances()
			shiftResistances.add(ElementalShiftResistanceEntry(myElement, currentResistances))
			val resistanceMap = parseActionScriptObject(rawResistances)
			for ((rawResistedObject, rawPercentage) in resistanceMap) {
				val percentage = parseInt(rawPercentage)
				val resistedElement = content.stats.elements.find { it.rawName == rawResistedObject }
				if (resistedElement != null) {
					currentResistances.elements.add(ElementalResistance(resistedElement, percentage / 100f))
				} else {
					val resistedEffect = content.stats.statusEffects.find { it.abbreviation == rawResistedObject }!!
					currentResistances.effects.add(EffectResistance(resistedEffect, percentage))
				}
			}
		}
	}

	val rawTurnOrderSprite = mdlMap["unique_sprite"]
	val (directionalTurnOrderSprite, objectTurnOrderSprite) = if (rawTurnOrderSprite != null) {
		val spriteName = parseFlashString(rawTurnOrderSprite, "monster unique_sprite")!!
		val directionalSprite = content.areas.characterSprites.find { it.name == spriteName }
		if (directionalSprite == null) {
			val objectSprite = importObjectSprites(spriteName)
			content.areas.objectSprites.add(objectSprite)
			Pair(null, objectSprite)
		} else Pair(directionalSprite, null)
	} else Pair(null, null)

	return Monster(
		name = name,
		displayName = displayName,
		animations = animations,
		className = parseFlashString(mdlMap["Class"]!!, "monster class")!!,
		type = content.stats.creatureTypes.find { it.name == typeName }!!,
		element = content.stats.elements.find { it.rawName == elementName }!!,
		baseStats = baseStats,
		playerStatModifier = playerStatModifier,
		hpPerLevel = hpPerLevel,
		attackPerLevelNumerator = attackPerLevelNumerator,
		attackPerLevelDenominator = attackPerLevelDenominator,
		critChance = parseInt(mdlMap["critical"]!!),

		// Before you ask: in the vanilla GiveEXP function, the amount is always multiplied by 2 for some reason
		experience = 2 * parseInt(mdlMap["EXP"]!!),
		loot = loot,
		plotLoot = plotLoot,
		dreamLoot = dreamLoot,
		weapon = parsePotentialEquipment(rawEquipmentMap["weapon"], content.items),
		shield = parsePotentialEquipment(rawEquipmentMap["shield"], content.items),
		helmet = parsePotentialEquipment(rawEquipmentMap["helmet"], content.items),
		armor = parsePotentialEquipment(rawEquipmentMap["armour"], content.items),
		accessory1 = parsePotentialEquipment(rawEquipmentMap["accs"], content.items),
		accessory2 = parsePotentialEquipment(rawEquipmentMap["accs2"], content.items),
		resistances = Resistances(elementalResistances, statusResistances),
		elementalShiftResistances = shiftResistances,
		attackEffects = attackEffects,
		initialEffects = initialEffects,
		actions = ArrayList(usedActions),
		strategies = strategies,
		meleeCounterAttacks = meleeCounterAttacks,
		rangedCounterAttacks = rangedCounterAttacks,
		id = UUID.nameUUIDFromBytes("MonsterImporter$name$displayName".encodeToByteArray()),
		directionalTurnOrderSprite = directionalTurnOrderSprite,
		objectTurnOrderSprite = objectTurnOrderSprite,
		unarmedAttackPower = unarmedAttack,
	)
}
