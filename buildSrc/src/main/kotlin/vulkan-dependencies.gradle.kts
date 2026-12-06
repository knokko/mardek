import gradle.kotlin.dsl.accessors._d7c1cb8291fcf7e869bfba85a0dc6ae2.ext

project.ext.set("lwjglNatives", arrayListOf(
	"natives-linux", "natives-linux-arm32", "natives-linux-arm64",
	"natives-linux-ppc64le", "natives-linux-riscv64", "natives-freebsd",
	"natives-windows", "natives-windows-x86", "natives-windows-arm64",
	"natives-macos", "natives-macos-arm64"
))

@Suppress("UNCHECKED_CAST")
project.ext.set("vulkanRuntimeDependencies", (project.ext.get("lwjglNatives") as ArrayList<String>).flatMap {
	val result = mutableListOf("org.lwjgl:lwjgl::$it")
	if (it.startsWith("natives-macos")) result.add("org.lwjgl:lwjgl-vulkan::$it")
	result.add("org.lwjgl:lwjgl-harfbuzz::$it")
	result.add("org.lwjgl:lwjgl-zstd::$it")
	result
})
