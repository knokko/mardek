package mardek.editor.client.audio

import mardek.audio.assertAlSuccess
import mardek.audio.assertAlcSuccess
import mardek.audio.readVorbis
import org.lwjgl.openal.AL
import org.lwjgl.openal.AL10.AL_BUFFER
import org.lwjgl.openal.AL10.AL_PLAYING
import org.lwjgl.openal.AL10.AL_SOURCE_STATE
import org.lwjgl.openal.AL10.alDeleteBuffers
import org.lwjgl.openal.AL10.alDeleteSources
import org.lwjgl.openal.AL10.alGenBuffers
import org.lwjgl.openal.AL10.alGenSources
import org.lwjgl.openal.AL10.alGetSourcei
import org.lwjgl.openal.AL10.alSourcePlay
import org.lwjgl.openal.AL10.alSourceStop
import org.lwjgl.openal.AL10.alSourcei
import org.lwjgl.openal.ALC
import org.lwjgl.openal.ALC10.alcCloseDevice
import org.lwjgl.openal.ALC10.alcCreateContext
import org.lwjgl.openal.ALC10.alcDestroyContext
import org.lwjgl.openal.ALC10.alcOpenDevice
import org.lwjgl.openal.EXTThreadLocalContext.alcSetThreadContext
import org.lwjgl.system.MemoryStack.stackPush
import java.nio.ByteBuffer
import java.nio.IntBuffer
import kotlin.use

class EditorAudioPlayer {

	private val device = alcOpenDevice(null as ByteBuffer?)
	private val context: Long
	private val source: Int

	private val bytesMapping = mutableMapOf<BytesWrapper, Int>()
	private val fileMapping = mutableMapOf<String, Int>()

	init {
		if (device == 0L) throw RuntimeException("alcOpenDevice returned 0")

		val caps = ALC.createCapabilities(device)
		assertAlcSuccess(device, "ALC.createCapabilities")

		this.context = assertAlcSuccess(device, alcCreateContext(device, null as IntBuffer?), "alcCreateContext")

		assertAlcSuccess(device, alcSetThreadContext(context), "alcSetThreadContext")
		AL.createCapabilities(caps)
		assertAlSuccess("AL.createCapabilities")

		this.source = assertAlSuccess(alGenSources(), "alGenSources")
	}

	private fun add(fileName: String?, bytes: ByteArray?) = stackPush().use { stack ->
		val pBuffer = stack.callocInt(1)
		alGenBuffers(pBuffer)
		assertAlSuccess("alGenBuffers")

		val buffer = pBuffer.get(0)
		readVorbis(fileName, bytes, buffer, stack)
		buffer
	}

	fun getOrCreate(oggBytes: ByteArray) = bytesMapping.computeIfAbsent(BytesWrapper(oggBytes)) {
		add(null, oggBytes)
	}

	fun getOrCreate(fileName: String) = fileMapping.computeIfAbsent(fileName) {
		add(fileName, null)
	}

	fun play(audio: Int) {
		val currentState = assertAlSuccess(
			alGetSourcei(source, AL_SOURCE_STATE), "alGetSourcei"
		)
		if (currentState == AL_PLAYING) stop()

		alSourcei(source, AL_BUFFER, audio)
		assertAlSuccess("alSourcei")
		alSourcePlay(source)
		assertAlSuccess("alSourcePlay")

	}

	fun stop() {
		alSourceStop(source)
		assertAlSuccess("alSourceStop")
	}

	fun destroy() {
		alSourceStop(source)
		assertAlSuccess("alSourceStop")

		stackPush().use { stack ->
			alDeleteSources(stack.ints(source))
			assertAlSuccess("alDeleteSources")

			val pBuffers = stack.callocInt(bytesMapping.size + fileMapping.size)
			for (buffer in bytesMapping.values + fileMapping.values) pBuffers.put(buffer)
			pBuffers.flip()

			alDeleteBuffers(pBuffers)
			assertAlSuccess("alDeleteBuffers")
		}

		assertAlcSuccess(device, alcSetThreadContext(0L), "alcSetThreadContext")
		alcDestroyContext(context)
		assertAlcSuccess(device, "alcDestroyContext")
		if (!alcCloseDevice(device)) throw RuntimeException("alcCloseDevice returned false")
	}
}

private class BytesWrapper(private val wrapped: ByteArray) {

	override fun equals(other: Any?) = other is BytesWrapper && wrapped.contentEquals(other.wrapped)

	override fun hashCode() = wrapped.contentHashCode()
}
