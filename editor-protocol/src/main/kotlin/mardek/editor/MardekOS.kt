package mardek.editor

/**
 * The target operating systems for which this game can be exported
 */
enum class MardekOS(val resourceName: String) {

	/**
	 * The most common OS + architecture: 64-bit Windows with an Intel or AMD processor
	 */
	WindowsX64("windows-x64"),

	/**
	 * Windows, but with an ARM processor (e.g. buy a Mac, uninstall the OS, install Windows)
	 */
	WindowsArm64("windows-arm64"),

	/**
	 * Linux computers, with the extremely common Intel or AMD processor
	 */
	LinuxX64("linux-x64"),

	/**
	 * Runs on Linux ARM64 computers (e.g. Asahi Linux)
	 */
	LinuxArm64("linux-arm64"),

	/**
	 * This is a fake `MardekOs` that targets a computer where the correct version of Java is installed,
	 * regardless of the OS that runs on the computer.
	 *
	 * When targeting this 'OS', no native executable will be generated, but the game can be run using `java -jar`,
	 * possibly via the helper scripts `mardek.sh` and `mardek.bat`.
	 *
	 * This is currently the only version that could run on macOS.
	 */
	Java("java");

	override fun toString() = resourceName

	companion object {
		fun getByName(name: String) = entries.firstOrNull {
			it.name.equals(name, ignoreCase = true) || it.resourceName.equals(name, ignoreCase = true)
		}
	}
}
