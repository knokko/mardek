package mardek.state.ingame.battle

import mardek.content.audio.FixedSoundEffects
import mardek.content.characters.PlayableCharacter
import mardek.content.stats.Element
import mardek.state.SoundQueue
import mardek.content.characters.CharacterState
import mardek.state.ingame.CampaignStatistics
import mardek.state.ingame.encyclopedia.EncyclopediaState
import mardek.content.util.Time
import mardek.state.settings.UserSettings

/**
 * This class is used as the 'parameter type' of several methods of [BattleState]. Using this class avoids the need to
 * repeat all parameters to every method invocation. It also makes it easier to add parameters, since they don't need
 * to be explicitly propagated between all methods.
 */
class BattleUpdateContext(

	/**
	 * The [mardek.state.ingame.CampaignState.characterStates]
	 */
	val characterStates: Map<PlayableCharacter, CharacterState>,

	/**
	 * The encyclopedia state, from [mardek.state.ingame.CampaignState.encyclopedia]
	 */
	val encyclopedia: EncyclopediaState,

	/**
	 * The campaign statistics, from [mardek.state.ingame.CampaignState.statistics]
	 */
	val statistics: CampaignStatistics,

	/**
	 * The user settings (the ones that can be configured in the "Options" section of the in-game menu)
	 */
	val settings: UserSettings,

	/**
	 * The [mardek.content.audio.AudioContent.fixedEffects]
	 */
	val sounds: FixedSoundEffects,

	/**
	 * The default basic attack/weapon element, normally `NONE`/`PHYSICAL` [Element]
	 */
	val defaultWeaponElement: Element,

	/**
	 * The queue where all sounds-to-be-played should be inserted
	 */
	val soundQueue: SoundQueue,

	/**
	 * The [mardek.state.ingame.CampaignState.time]
	 */
	val campaignTime: Time,
) {
	internal constructor() : this(
		emptyMap(), EncyclopediaState(), CampaignStatistics(),
		UserSettings.defaultSettings(), FixedSoundEffects(),
		Element(), SoundQueue(), Time.ZERO,
	)
}
