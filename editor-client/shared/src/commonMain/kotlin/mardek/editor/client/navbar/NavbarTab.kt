package mardek.editor.client.navbar

enum class NavbarTab(val category: NavbarCategory, val overrideDisplayName: String? = null) {

	Exporting(NavbarCategory.Main),
	Sprites(NavbarCategory.Main),

	Elements(NavbarCategory.Stats),
	StatusEffects(NavbarCategory.Stats, "Status effects"),
	CreatureTypes(NavbarCategory.Stats, "Creature types"),

	Items(NavbarCategory.Items),
	ItemTypes(NavbarCategory.Items, "Item types");

	val displayName: String
		get() = overrideDisplayName ?: name
}
