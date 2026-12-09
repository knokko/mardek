package mardek.game.battle

import mardek.game.TestingInstance
import mardek.game.pressKeyEvent
import mardek.game.releaseKeyEvent
import mardek.game.repeatKeyEvent
import mardek.game.testRendering
import mardek.input.InputKey
import mardek.input.InputManager
import mardek.state.GameStateUpdateContext
import mardek.state.SoundQueue
import mardek.state.ingame.CampaignState
import mardek.state.ingame.InGameState
import mardek.state.ingame.battle.BattleMoveSelectionAttack
import mardek.state.ingame.battle.BattleStateMachine
import mardek.content.battle.Enemy
import mardek.content.characters.CharacterState
import mardek.content.util.Time
import mardek.state.ingame.area.AreaState
import mardek.state.ingame.area.AreaSuspensionBattle
import mardek.state.settings.UserSettings
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertInstanceOf
import org.junit.jupiter.api.assertNull
import java.awt.Color
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

object TestSkills {

	fun testSmiteEvilFlow(instance: TestingInstance) {
		instance.apply {
			val state = InGameState(simpleCampaignState(), "test")
			val smiteEvil = heroMardek.characterClass.skillClass.actions.find { it.name == "Smite Evil" }!!
			val monster = content.battle.monsters.find { it.name == "monster" }!!

			// Make sure Mardek gets on turn first, since his sword cannot miss
			val mardekState = state.campaign.characterStates[heroMardek]!!
			mardekState.currentLevel = 50
			mardekState.currentMana = 20
			val ring = content.items.items.find { it.displayName == "RingOfAGL+2" }!!
			mardekState.equipment[heroMardek.characterClass.equipmentSlots[4]] = ring
			mardekState.equipment[heroMardek.characterClass.equipmentSlots[5]] = ring

			val deuganState = state.campaign.characterStates[heroDeugan]!!
			deuganState.currentLevel = 5

			startSimpleBattle(state.campaign, arrayOf(Enemy(monster, 10), Enemy(monster, 10), null, null))

			val input = InputManager()
			val soundQueue = SoundQueue()
			fun context(timeStep: Duration) = CampaignState.UpdateContext(
				GameStateUpdateContext(
					content, titleContent, input, soundQueue,
					timeStep, UserSettings.defaultSettings()
				), ""
			)

			state.update(context(1.seconds))

			val battle = ((state.campaign.state as AreaState).suspension as AreaSuspensionBattle).battle
			val mardek = battle.livingPlayers()[0]
			val monsterState = battle.livingOpponents()[0]
			battle.state.let {
				assertTrue(it is BattleStateMachine.SelectMove)
				assertSame(mardek, (it as BattleStateMachine.SelectMove).onTurn)
				assertEquals(BattleMoveSelectionAttack(null), it.selectedMove)
			}

			input.postEvent(pressKeyEvent(InputKey.MoveLeft))
			input.postEvent(releaseKeyEvent(InputKey.MoveLeft))
			input.postEvent(pressKeyEvent(InputKey.Interact))
			input.postEvent(repeatKeyEvent(InputKey.Interact))
			input.postEvent(repeatKeyEvent(InputKey.Interact))
			input.postEvent(releaseKeyEvent(InputKey.Interact))
			state.update(context(1.milliseconds))

			val sounds = content.audio.fixedEffects
			assertSame(sounds.ui.scroll2, soundQueue.take())
			assertSame(sounds.ui.scroll1, soundQueue.take())
			assertSame(sounds.ui.clickConfirm, soundQueue.take())
			assertSame(sounds.ui.clickConfirm, soundQueue.take())
			assertNull(soundQueue.take())

			assertEquals(1452, monsterState.currentHealth)
			battle.state.let {
				assertTrue(it is BattleStateMachine.MeleeAttack.MoveTo)
				assertSame(mardek, (it as BattleStateMachine.MeleeAttack.MoveTo).attacker)
				assertSame(monsterState, it.target)
				assertSame(smiteEvil, it.skill)
				assertFalse(it.finished)
			}

			val playerColors = arrayOf(
				Color(129, 129, 79), // Mardek pants
				Color(70, 117, 33), // Deugan coat
			)
			val monsterColor = arrayOf(Color(85, 56, 133))
			val notMasteredColors = arrayOf(
				Color(254, 95, 95), // Text color
				Color(126, 0, 0), // Shadow color
			)

			state.update(context(1.seconds))
			testRendering(
				state, 800, 450, "smite-evil1",
				playerColors + monsterColor, emptyArray(),
				soundQueue = soundQueue,
			)
			assertTrue((battle.state as BattleStateMachine.MeleeAttack.MoveTo).finished)
			state.update(context(1.seconds))
			assertNull(soundQueue.take())
			battle.state.let {
				assertTrue(it is BattleStateMachine.MeleeAttack.Strike)
				assertSame(mardek, (it as BattleStateMachine.MeleeAttack.Strike).attacker)
				assertSame(monsterState, it.target)
				assertSame(smiteEvil, it.skill)
				assertFalse(it.finished)
				assertFalse(it.canDealDamage)
			}

			assertEquals(0, mardekState.experienceToNextLevel)
			assertEquals(0, deuganState.experienceToNextLevel)

			state.update(context(1.seconds))
			testRendering(
				state, 800, 450, "smite-evil2",
				playerColors + monsterColor, emptyArray(),
				soundQueue = soundQueue,
			)
			assertTrue((battle.state as BattleStateMachine.MeleeAttack.Strike).canDealDamage)
			assertTrue((battle.state as BattleStateMachine.MeleeAttack.Strike).finished)
			state.update(context(1.seconds))

			// If it's a critical hit, the crit sound should be played
			val maybeCriticalHit = soundQueue.take()
			if (maybeCriticalHit != null) assertSame(sounds.battle.critical, maybeCriticalHit)
			assertNull(soundQueue.take())

			assertEquals(0, monsterState.currentHealth)
			battle.state.let {
				assertTrue(it is BattleStateMachine.MeleeAttack.JumpBack)
				assertSame(mardek, (it as BattleStateMachine.MeleeAttack.JumpBack).attacker)
				assertSame(monsterState, it.target)
				assertSame(smiteEvil, it.skill)
				assertFalse(it.finished)
			}

			// - Base EXP of monster is 300 * 2 = 600
			// - Monster is level 10, Deugan level 5, Mardek level 50
			// - Basic attacks should grant 200 * monster level / player level EXP
			// - Kills should grant half of the XP to other players
			assertEquals((600 + 200) * 10 / 50, mardekState.experienceToNextLevel)
			assertEquals(600 / 2 * 10 / 5, deuganState.experienceToNextLevel)
			assertEquals(1, mardekState.performance.numMeleeAttacks)
			assertEquals(1452, mardekState.performance.damageDealt)
			assertEquals(1, mardekState.performance.numKills)
			assertEquals(1, state.campaign.statistics.numKills)

			state.update(context(1.seconds))
			testRendering(
				state, 800, 750, "smite-evil3",
				playerColors + monsterColor + notMasteredColors, emptyArray(),
				soundQueue = soundQueue,
			)
			assertTrue((battle.state as BattleStateMachine.MeleeAttack.JumpBack).finished)
			state.update(context(1.seconds))
			assertInstanceOf<BattleStateMachine.NextTurn>(battle.state)

			// Note that the Smite Evil sound effect is the critical hit sound effect
			assertSame(sounds.battle.critical, soundQueue.take())
			assertNull(soundQueue.take())

			state.update(context(1.seconds))
			battle.state.let {
				assertSame(battle.livingPlayers()[1], (it as BattleStateMachine.SelectMove).onTurn)
				assertEquals(BattleMoveSelectionAttack(null), it.selectedMove)
			}
			testRendering(
				state, 800, 450, "smite-evil4",
				playerColors + monsterColor, emptyArray(),
				soundQueue = soundQueue,
			)
			assertSame(sounds.ui.scroll2, soundQueue.take())
			assertNull(soundQueue.take())
		}
	}

	fun testRecoverFlow(instance: TestingInstance) {
		instance.apply {
			val campaign = simpleCampaignState()
			val state = InGameState(campaign, "test")
			val recover = heroDeugan.characterClass.skillClass.actions.find { it.name == "Recover" }!!
			val poison = content.stats.statusEffects.find { it.abbreviation == "PSN" }!!

			val deuganState = campaign.characterStates[heroDeugan]!!
			deuganState.currentHealth = 10
			deuganState.currentMana = 20
			deuganState.activeStatusEffects.add(poison)
			deuganState.skillMastery[recover] = recover.masteryPoints

			startSimpleBattle(campaign)

			val input = InputManager()
			val soundQueue = SoundQueue()
			fun context(timeStep: Duration) = CampaignState.UpdateContext(
				GameStateUpdateContext(
					content, titleContent, input, soundQueue,
					timeStep, UserSettings.defaultSettings()
				), ""
			)

			state.update(context(1.milliseconds))
			state.update(context(1.seconds))
			state.update(context(1.milliseconds))

			val battle = ((campaign.state as AreaState).suspension as AreaSuspensionBattle).battle
			val deugan = battle.livingPlayers()[1]
			battle.state.let {
				assertInstanceOf<BattleStateMachine.SelectMove>(it)
				assertSame(deugan, it.onTurn)
				assertEquals(BattleMoveSelectionAttack(null), it.selectedMove)
			}

			input.postEvent(pressKeyEvent(InputKey.MoveLeft))
			input.postEvent(releaseKeyEvent(InputKey.MoveLeft))
			input.postEvent(pressKeyEvent(InputKey.Interact))
			input.postEvent(releaseKeyEvent(InputKey.Interact))
			input.postEvent(pressKeyEvent(InputKey.MoveUp))
			input.postEvent(releaseKeyEvent(InputKey.MoveUp))
			input.postEvent(pressKeyEvent(InputKey.Interact))
			input.postEvent(repeatKeyEvent(InputKey.Interact))
			input.postEvent(releaseKeyEvent(InputKey.Interact))
			state.update(context(1.milliseconds))

			// Deugan should take 4 damage from poison (5% of 80)
			assertEquals(80, deugan.maxHealth)
			assertEquals(10 - 4, deugan.currentHealth)
			assertEquals(setOf(poison), deugan.statusEffects)
			assertEquals(4, deuganState.performance.damageReceived)

			val castSkill = battle.state as BattleStateMachine.CastSkill
			assertSame(deugan, castSkill.caster)
			assertArrayEquals(arrayOf(deugan), castSkill.targets)
			assertSame(recover, castSkill.skill)
			assertNull(castSkill.reactionChallenge)
			assertNull(castSkill.calculatedDamage)
			assertFalse(castSkill.canSpawnTargetParticles)
			assertEquals(Time.ZERO, castSkill.targetParticlesSpawnTime)
			assertFalse(castSkill.hasPlayedChargeSoundEffect)

			val playerColors = arrayOf(
				Color(129, 129, 79), // Mardek pants
				Color(70, 117, 33), // Deugan coat
			)
			val monsterColor = arrayOf(Color(85, 56, 133))

			while (soundQueue.take() != null) soundQueue.take()
			repeat(100) {
				state.update(context(10.milliseconds))
			}
			assertSame(content.audio.fixedEffects.battle.chargeSpell, soundQueue.take())
			assertNull(soundQueue.take())
			assertTrue(castSkill.hasPlayedChargeSoundEffect)
			testRendering(
				state, 800, 450, "recover1",
				playerColors + monsterColor, emptyArray(),
			)
			assertTrue(castSkill.canSpawnTargetParticles)

			val beforeUpdateTime = campaign.time.virtual
			state.update(context(1.seconds))
			assertTrue(castSkill.targetParticlesSpawnTime.virtual > beforeUpdateTime)

			state.update(context(1.seconds))
			testRendering(
				state, 800, 450, "recover2",
				playerColors + monsterColor, emptyArray(),
			)
			state.update(context(1.seconds))
			assertArrayEquals(arrayOf(null), castSkill.calculatedDamage)

			assertEquals(deugan.maxHealth, deugan.currentHealth)
			assertEquals(0, deugan.currentMana)
			assertEquals(0, deugan.statusEffects.size)
			assertEquals(deugan.maxHealth, deugan.currentHealth)
			assertInstanceOf<BattleStateMachine.NextTurn>(battle.state)

			assertEquals(4, deuganState.performance.damageReceived)
			assertEquals(1, deuganState.performance.numMagicSkills)

			// Deugan should heal from (10 - 4 = 6) hp to 80 hp
			assertEquals(74, deuganState.performance.damageDealt)

			state.update(context(1.seconds))
			val selection = battle.state as BattleStateMachine.SelectMove
			assertSame(battle.livingPlayers()[0], selection.onTurn)
			assertEquals(BattleMoveSelectionAttack(null), selection.selectedMove)
		}
	}

	fun testHuffPuffFlow(instance: TestingInstance) {
		instance.apply {
			val updateContext = createUpdateContext(10.milliseconds)
			val state = InGameState(simpleCampaignState(), "puff")

			performTimelineTransition(
				updateContext, state.campaign,
				"MainTimeline", "Searching for the fallen 'star'"
			)

			val huffPuff = childMardek.characterClass.skillClass.actions.find { it.name == "Huff-Puff" }!!

			val mardekState = state.campaign.characterStates[childMardek]!!
			assertEquals(50, mardekState.determineMaxHealth(
				childMardek.baseStats, emptySet()
			))
			mardekState.currentHealth = 40
			mardekState.currentMana = 10
			mardekState.equipment[childMardek.characterClass.equipmentSlots[3]] = content.items.items.find {
				it.displayName == "Tunic"
			}!!

			startSimpleBattle(state.campaign)

			state.update(updateContext)
			repeat(101) {
				state.update(updateContext)
			}

			val battle = ((state.campaign.state as AreaState).suspension as AreaSuspensionBattle).battle
			val mardek = battle.livingPlayers()[0]
			battle.state.let {
				assertInstanceOf<BattleStateMachine.SelectMove>(it)
				assertSame(mardek, it.onTurn)
				assertEquals(BattleMoveSelectionAttack(null), it.selectedMove)
			}

			updateContext.input.postEvent(pressKeyEvent(InputKey.MoveLeft))
			updateContext.input.postEvent(releaseKeyEvent(InputKey.MoveLeft))
			updateContext.input.postEvent(pressKeyEvent(InputKey.Interact))
			updateContext.input.postEvent(releaseKeyEvent(InputKey.Interact))
			updateContext.input.postEvent(pressKeyEvent(InputKey.MoveUp))
			updateContext.input.postEvent(releaseKeyEvent(InputKey.MoveUp))
			updateContext.input.postEvent(pressKeyEvent(InputKey.Interact))
			updateContext.input.postEvent(repeatKeyEvent(InputKey.Interact))
			updateContext.input.postEvent(releaseKeyEvent(InputKey.Interact))
			state.update(updateContext)

			assertEquals(40, mardek.currentHealth)
			val castSkill = battle.state as BattleStateMachine.CastSkill
			assertSame(mardek, castSkill.caster)
			assertArrayEquals(arrayOf(mardek), castSkill.targets)
			assertSame(huffPuff, castSkill.skill)
			assertNull(castSkill.reactionChallenge)
			assertNull(castSkill.calculatedDamage)
			assertFalse(castSkill.canSpawnTargetParticles)
			assertEquals(Time.ZERO, castSkill.targetParticlesSpawnTime)

			val playerColors = arrayOf(
				Color(255, 204, 153), // Skin color
				Color(195, 157, 79), // Deugan hair
			)
			val monsterColor = arrayOf(Color(85, 56, 133))

			while (updateContext.soundQueue.take() != null) updateContext.soundQueue.take()
			repeat(100) {
				state.update(updateContext)
			}
			assertNull(updateContext.soundQueue.take())
			testRendering(
				state, 800, 450, "huff-puff1",
				playerColors + monsterColor, emptyArray(),
			)
			assertTrue(castSkill.canSpawnTargetParticles)
			assertFalse(castSkill.hasPlayedChargeSoundEffect) // No charge-up for huff-puff

			val beforeUpdateTime = state.campaign.time.virtual
			repeat(100) {
				state.update(updateContext)
			}
			assertTrue(castSkill.targetParticlesSpawnTime.virtual > beforeUpdateTime)

			repeat(100) {
				state.update(updateContext)
			}
			testRendering(
				state, 800, 450, "huff-puff2",
				playerColors + monsterColor, emptyArray(),
			)
			repeat(100) {
				state.update(updateContext)
			}
			assertArrayEquals(arrayOf(null), castSkill.calculatedDamage)

			assertEquals(50, mardek.currentHealth)
			assertEquals(6, mardek.currentMana)
			assertInstanceOf<BattleStateMachine.SelectMove>(battle.state)

			// Mardek healed himself from 30 hp to 40 hp
			assertEquals(10, mardekState.performance.damageDealt)
			assertEquals(0, mardekState.performance.damageReceived)
			assertEquals(1, mardekState.performance.numMagicSkills)
			assertEquals(0, mardekState.performance.numMeleeAttacks)
		}
	}

	fun testFireBreathFlow(instance: TestingInstance) {
		instance.apply {
			val state = InGameState(simpleCampaignState(), "test")
			val sslenck = content.playableCharacters.find { it.name == "Sslen'ck" }!!
			val fireBreath = sslenck.characterClass.skillClass.actions.find { it.name == "Fire Breath" }!!
			val monster = content.battle.monsters.find { it.name == "monster" }!!

			// Make sure Sslenck has enough mana, and one-shots the monster
			val sslenckState = CharacterState()
			state.campaign.characterStates[sslenck] = sslenckState
			sslenckState.currentLevel = 99
			sslenckState.currentMana = 20
			sslenckState.currentHealth = 100
			sslenckState.skillMastery[fireBreath] = fireBreath.masteryPoints
			sslenckState.equipment[sslenck.characterClass.equipmentSlots[0]] = content.items.items.find { it.displayName.contains("Axe") }!!

			state.campaign.party[0] = sslenck
			state.campaign.party[1] = null
			startSimpleBattle(state.campaign, arrayOf(Enemy(monster, 10), Enemy(monster, 10), null, null))

			val input = InputManager()
			val soundQueue = SoundQueue()
			fun context(timeStep: Duration) = CampaignState.UpdateContext(
				GameStateUpdateContext(
					content, titleContent, input, soundQueue,
					timeStep,UserSettings.defaultSettings()
				), ""
			)

			state.update(context(1.milliseconds))
			state.update(context(1.seconds))

			val battle = ((state.campaign.state as AreaState).suspension as AreaSuspensionBattle).battle
			val battleSslenck = battle.livingPlayers()[0]
			val monsterState = battle.livingOpponents()[0]
			battle.state.let {
				assertTrue(it is BattleStateMachine.SelectMove)
				assertSame(battleSslenck, (it as BattleStateMachine.SelectMove).onTurn)
				assertEquals(BattleMoveSelectionAttack(null), it.selectedMove)
			}

			val playerColors = arrayOf(
				Color(90, 52, 22), // Armor color
				Color(80, 136, 45), // Skin color
			)
			val monsterColor = arrayOf(Color(85, 56, 133))

			testRendering(
				state, 800, 450, "fire-breath0",
				playerColors + monsterColor, emptyArray(),
			)

			input.postEvent(pressKeyEvent(InputKey.MoveLeft))
			input.postEvent(releaseKeyEvent(InputKey.MoveLeft))
			input.postEvent(pressKeyEvent(InputKey.Interact))
			input.postEvent(repeatKeyEvent(InputKey.Interact))
			input.postEvent(repeatKeyEvent(InputKey.Interact))
			input.postEvent(releaseKeyEvent(InputKey.Interact))
			state.update(context(1.milliseconds))

			assertEquals(1452, monsterState.currentHealth)
			battle.state.let {
				assertTrue(it is BattleStateMachine.BreathAttack.MoveTo)
				assertSame(battleSslenck, (it as BattleStateMachine.BreathAttack.MoveTo).attacker)
				assertSame(monsterState, it.targets[0])
				assertSame(fireBreath, it.skill)
				assertFalse(it.finished)
			}

			state.update(context(1.seconds))
			testRendering(
				state, 800, 450, "fire-breath1",
				playerColors + monsterColor, emptyArray(),
			)
			assertTrue((battle.state as BattleStateMachine.BreathAttack.MoveTo).finished)
			state.update(context(1.seconds))
			battle.state.let {
				assertTrue(it is BattleStateMachine.BreathAttack.Attack)
				assertSame(battleSslenck, (it as BattleStateMachine.BreathAttack.Attack).attacker)
				assertSame(monsterState, it.targets[0])
				assertSame(fireBreath, it.skill)
				assertFalse(it.finished)
				assertFalse(it.canDealDamage)
			}

			state.update(context(1.5.seconds))
			testRendering(
				state, 800, 450, "fire-breath2",
				playerColors + monsterColor, emptyArray()
			)
			assertTrue((battle.state as BattleStateMachine.BreathAttack.Attack).canDealDamage)
			assertTrue((battle.state as BattleStateMachine.BreathAttack.Attack).finished)
			state.update(context(1.seconds))
			assertEquals(0, monsterState.currentHealth)
			battle.state.let {
				assertTrue(it is BattleStateMachine.BreathAttack.JumpBack)
				assertSame(battleSslenck, (it as BattleStateMachine.BreathAttack.JumpBack).attacker)
				assertSame(monsterState, it.targets[0])
				assertSame(fireBreath, it.skill)
				assertFalse(it.finished)
			}

			assertEquals(1, sslenckState.performance.numKills)
			assertEquals(1, sslenckState.performance.numMagicSkills)
			assertEquals(1452, sslenckState.performance.damageDealt)
			assertEquals(0, sslenckState.performance.numMeleeAttacks)

			state.update(context(1.seconds))
			testRendering(
				state, 800, 450, "fire-breath3",
				playerColors + monsterColor, emptyArray(),
			)
			assertTrue((battle.state as BattleStateMachine.BreathAttack.JumpBack).finished)

			state.update(context(1.milliseconds))
			state.update(context(1.seconds))
			assertSame(
				battle.livingOpponents()[0],
				(battle.state as BattleStateMachine.MeleeAttack.MoveTo).attacker,
			)
		}
	}
}
