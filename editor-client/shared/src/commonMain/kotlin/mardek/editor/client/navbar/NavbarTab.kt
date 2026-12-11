package mardek.editor.client.navbar

enum class NavbarTab(val category: NavbarCategory, val overrideDisplayName: String? = null) {

	Exporting(NavbarCategory.Main),

	Elements(NavbarCategory.Stats),
	StatusEffects(NavbarCategory.Stats, "Status effects"),
	CreatureTypes(NavbarCategory.Stats, "Creature types"),

	Items(NavbarCategory.Items),
	ItemTypes(NavbarCategory.Items, "Item types"),

	Sprites(NavbarCategory.Ui),
	Fonts(NavbarCategory.Ui);

	val displayName: String
		get() = overrideDisplayName ?: name
}
