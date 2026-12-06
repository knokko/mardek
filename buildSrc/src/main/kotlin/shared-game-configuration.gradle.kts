import java.net.URI

val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

plugins {
	java
	id("knokko-reposilite")
	id("vulkan-dependencies")
}

java {
	withSourcesJar()
}

repositories {
	mavenCentral()

	// Used for LWJGL and JOML
	maven {
		name = "sonatype"
		url = URI("https://central.sonatype.com/repository/maven-snapshots")
		content {
			includeGroup("org.joml")
			includeGroup("org.lwjgl")
		}
	}
}

dependencies {
	implementation(platform("org.lwjgl:lwjgl-bom:${libs.findVersion("lwjgl").get()}"))
	testImplementation(platform("org.junit:junit-bom:5.12.2"))
	testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

project.ext.set("vulkanImplementationDependencies", arrayListOf(
	libs.findLibrary("vk-boiler").get(),
	libs.findLibrary("joml").get(),
	libs.findLibrary("lwjgl").get(),
	libs.findLibrary("lwjgl-vulkan").get(),
	libs.findLibrary("lwjgl-harfbuzz").get(),
))

tasks.named<Test>("test") {
	useJUnitPlatform()

	jvmArgs("--add-exports", "java.base/jdk.internal.misc=ALL-UNNAMED")
	jvmArgs("--enable-native-access", "ALL-UNNAMED")

	minHeapSize = "512m"
	maxHeapSize = "2g"
}
