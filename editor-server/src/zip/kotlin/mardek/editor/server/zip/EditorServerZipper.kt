package mardek.editor.server.zip

import java.io.BufferedOutputStream
import java.io.File
import java.nio.file.Files
import mardek.content.Content
import mardek.editor.EDITOR_KEY_ALIAS
import mardek.editor.util.includeDirectory
import mardek.editor.util.includeFile
import mardek.editor.util.writeTextFile
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream
import java.util.UUID
import java.util.stream.Collectors

fun main(args: Array<String>) {
	if (args.size != 1) {
		throw RuntimeException("You should use ./gradlew zipEditorServer --args=\"SERVER_IP\"")
	}
	val serverIp = args[0]

	val serverJar = File("${Content.RESOURCES_DIRECTORY}/../editor-server/build/libs/editor-server-all.jar")
	val contentBits = File("${Content.RESOURCES_DIRECTORY}/../editor-server/content.bits")
	val musicFolder = File("${Content.RESOURCES_DIRECTORY}/music")
	val outputFile = File("./editor-server.zip")
	println("Writing to ${outputFile.absolutePath}...")
	val zipOutput = ZipArchiveOutputStream(BufferedOutputStream(Files.newOutputStream(outputFile.toPath())))

	includeFile(zipOutput, serverJar, "/mardek-editor-server/resources/editor-server.jar")
	includeFile(zipOutput, contentBits, "/mardek-editor-server/editor-server/content.bits")
	includeDirectory(zipOutput, musicFolder, "/mardek-editor-server/resources/music/")

	val keyStoreFile = Files.createTempFile("keystore", ".p12").toFile()
	keyStoreFile.delete()
	val password = UUID.randomUUID().toString()
	val generateKeyStore = Runtime.getRuntime().exec(arrayOf(
		"keytool", "-genkeypair", "-keystore", keyStoreFile.absolutePath, "-storetype", "PKCS12",
		"-storepass", password, "-alias", EDITOR_KEY_ALIAS, "-keyalg", "RSA", "-keysize", "2048",
		"-validity", "99999", "-dname", "CN=$serverIp"
	))
	val generateKeyStoreResult = generateKeyStore.waitFor()
	if (generateKeyStoreResult != 0) {
		println("errors are ${generateKeyStore.errorReader().lines().collect(Collectors.joining("\n"))}")
		println("output was ${generateKeyStore.inputReader().lines().collect(Collectors.joining("\n"))}")
		throw RuntimeException("keytool (keystore) failed with $generateKeyStoreResult")
	}

	val publicKeyFile = Files.createTempFile("public", ".pem").toFile()
	publicKeyFile.delete()
	val generatePublicKey = Runtime.getRuntime().exec(arrayOf(
		"keytool", "-exportcert", "-keystore", keyStoreFile.absolutePath,
		"-storepass", password, "-alias", EDITOR_KEY_ALIAS, "-rfc", "-file", publicKeyFile.absolutePath,
	), null, null)
	val generatePublicKeyResult = generatePublicKey.waitFor()
	if (generatePublicKeyResult != 0) {
		println("errors are ${generatePublicKey.errorReader().lines().collect(Collectors.joining("\n"))}")
		println("output was ${generatePublicKey.inputReader().lines().collect(Collectors.joining("\n"))}")
		throw RuntimeException("keytool (public key) failed with $generatePublicKeyResult")
	}

	includeFile(zipOutput, keyStoreFile, "/mardek-editor-server/editor-server/certificate/key-store.p12")
	includeFile(zipOutput, publicKeyFile, "/mardek-editor-server/editor-server/certificate/public-certificate.pem")
	keyStoreFile.delete()
	publicKeyFile.delete()

	writeTextFile(
		zipOutput,
		"/mardek-editor-server/editor-server/server.properties",
		arrayOf("ip=$serverIp", "port=39657", "password=$password")
	)
	writeTextFile(zipOutput, "/mardek-editor-server/run", arrayOf(
		"#!/usr/bin/env bash",
		"SCRIPT_DIR=\$( cd -- \"\$( dirname -- \"\${BASH_SOURCE[0]}\" )\" &> /dev/null && pwd )",
		"cd \$SCRIPT_DIR && java -XX:+UseZGC -XX:ZUncommitDelay=10 -XX:SoftMaxHeapSize=500m -jar ./resources/editor-server.jar"
	), makeExecutable = true)
	writeTextFile(zipOutput, "/mardek-editor-server/run.bat", arrayOf(
		"cd %~dp0",
		"java -XX:+UseZGC -XX:ZUncommitDelay=10 -XX:SoftMaxHeapSize=500m -jar resources/editor-server.jar",
	))

	zipOutput.finish()
	zipOutput.flush()
	zipOutput.close()
}
