package mardek.editor.client.navbar

enum class NavbarTab(val category: NavbarCategory, val overrideDisplayName: String? = null) {

	Exporting(NavbarCategory.Main),

	Elements(NavbarCategory.Stats),
	StatusEffects(NavbarCategory.Stats, "Status effects"),
	CreatureTypes(NavbarCategory.Stats, "Creature types"),

	Items(NavbarCategory.Items),
	PlotItems(NavbarCategory.Items, "Plot items"),
	ItemTypes(NavbarCategory.Items, "Item types"),

	Areas(NavbarCategory.Areas),
	DirectionalSprites(NavbarCategory.Areas, "Character sprites"),
	ObjectSprites(NavbarCategory.Areas, "Object sprites"),

	SkillClasses(NavbarCategory.Skills, "Classes"),
	ReactionSkills(NavbarCategory.Skills, "Reactions"),
	PassiveSkills(NavbarCategory.Skills, "Passives"),

	Monsters(NavbarCategory.Battle),

	PlayableCharacters(NavbarCategory.Players, "Characters"),
	CharacterClasses(NavbarCategory.Players, "Classes"),

	Particles(NavbarCategory.Particles),
	ParticleSprites(NavbarCategory.Particles, "Sprites"),

	Portraits(NavbarCategory.Portraits),

	MusicTracks(NavbarCategory.Audio, "Music tracks"),
	MusicCategories(NavbarCategory.Audio, "Music categories"),
	SoundEffects(NavbarCategory.Audio, "Sound effects"),
	FixedSoundEffects(NavbarCategory.Audio, "Fixed sound effects"),

	UiSprites(NavbarCategory.Ui, "Sprites"),
	Fonts(NavbarCategory.Ui);

	val displayName: String
		get() = overrideDisplayName ?: name
}
