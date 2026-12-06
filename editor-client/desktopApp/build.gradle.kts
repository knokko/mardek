plugins {
    id("compose-repositories")
    id("vulkan-dependencies")
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":editor-client:shared"))

    implementation(libs.vk.boiler)
    implementation(libs.memory.query)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
    for (natives in (project.ext.get("lwjglNatives") as ArrayList<*>)) {
        runtimeOnly("org.lwjgl:lwjgl-nfd::$natives")
        runtimeOnly("org.lwjgl:lwjgl-stb::$natives")
    }
}

tasks.register("runEditorClient", JavaExec::class) {
    group = "Editor"
    description = "Runs the editor client"
    classpath(sourceSets.main.get().runtimeClasspath)
    mainClass = "mardek.editor.client.EditorClientMainKt"
    standardInput = System.`in`
    jvmArgs("-XX:+UseZGC")
    jvmArgs("-XX:ZUncommitDelay=1")
    jvmArgs("-XX:SoftMaxHeapSize=500m")
    jvmArgs("--add-exports", "java.base/jdk.internal.misc=ALL-UNNAMED")
    jvmArgs("--enable-native-access", "ALL-UNNAMED")
}

tasks.test {
    failOnNoDiscoveredTests = false
}

tasks.shadowJar {
    for (nativesFolder in arrayOf("windows", "linux", "macos", "freebsd")) {
        exclude("$nativesFolder/**/harfbuzz/**")
        exclude("$nativesFolder/**/openal/**")
        exclude("$nativesFolder/**/sdl/**")
        exclude("$nativesFolder/**/stb/**")
        exclude("$nativesFolder/**/zstd/**")
    }
    exclude("org/lwjgl/openal/**")
    exclude("org/lwjgl/sdl/**")
    exclude("org/lwjgl/system/**")
    exclude("org/lwjgl/vulkan/**")
    exclude("org/joml/**")
    exclude("mardek/audio/**")
    exclude("mardek/content/**")
    exclude("mardek/game/**")
    exclude("mardek/input/**")
    exclude("mardek/renderer/**")
    exclude("mardek/state/**")
    exclude("com/github/knokko/boiler/builders/**")
    exclude("com/github/knokko/boiler/commands/**")
    exclude("com/github/knokko/boiler/memory/**")
    exclude("com/github/knokko/boiler/pipelines/**")
    exclude("com/github/knokko/boiler/window/**")
    exclude("com/github/knokko/boiler/xr/**")
    manifest {
        attributes["Main-Class"] = "mardek.editor.client.EditorClientMainKt"
        attributes["Enable-Native-Access"] = "ALL-UNNAMED"
        attributes["Add-Exports"] = "java.base/jdk.internal.misc"
        attributes["Class-Path"] = "../game/build/libs/mardek.jar"
    }
}
