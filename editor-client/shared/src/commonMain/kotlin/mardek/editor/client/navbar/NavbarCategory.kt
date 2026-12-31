package mardek.editor.client.navbar

enum class NavbarCategory(private val overrideDisplayName: String? = null) {
	Main,
	Stats,
	Items,
	Areas,
	Skills,
	Battle,
	Players,
	Particles,
	Portraits,
	Audio,
	Ui("UI");

	val displayName: String
		get() = overrideDisplayName ?: name
}
