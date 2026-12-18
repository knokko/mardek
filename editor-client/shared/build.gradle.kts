plugins {
    id("compose-repositories")
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-datetime-jvm:0.7.1")
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            api(project(":editor-protocol"))
            implementation(project(":audio"))
            implementation(project(":client-export-helper"))
            implementation(project(":bitser-kwik"))
            implementation(project(":vk2d"))
            implementation(project(":zstd-streams"))
            implementation(project(":state"))
            implementation(project(":input"))
            implementation(project(":game"))
            implementation(libs.vk.boiler)
            implementation(libs.memory.query)
            implementation(libs.kwik)
            for (format in arrayOf("kim1", "kim3", "bc1", "bc7")) {
                implementation("com.github.knokko.vk-compressor:$format:${libs.versions.vk.compressor.get()}")
            }
            implementation(libs.lwjgl.nfd)
            implementation(libs.lwjgl.openal)
            implementation(libs.lwjgl.stb)
            implementation(libs.lwjgl.vma)
            implementation(libs.lwjgl.vulkan)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
