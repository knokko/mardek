plugins {
	id("java-library")
	id("knokko-reposilite")
	alias(libs.plugins.kotlinJvm)
}

dependencies {
	api(project(":bitser"))
	api(project(":content"))
	compileOnly("com.github.knokko.vk-compressor:kim3:${libs.versions.vk.compressor.get()}")
	api(libs.apache.commons.compress)
}
