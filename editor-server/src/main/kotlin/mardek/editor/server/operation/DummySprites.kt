package mardek.editor.server.operation

import com.github.knokko.compressor.Kim3Compressor
import mardek.content.sprite.BcSprite
import mardek.content.sprite.KimSprite
import java.nio.ByteBuffer

object DummySprites {

	private val DEFAULT_KIM3_DATA = run {
		val kimCompressor = Kim3Compressor(ByteBuffer.allocate(4), 1, 1)
		val compressedBytes = ByteBuffer.allocate(kimCompressor.intSize * 4)
		kimCompressor.compress(compressedBytes)

		val compressedInts = IntArray(kimCompressor.intSize)
		for (index in 0 until kimCompressor.intSize) {
			compressedInts[index] = compressedBytes.getInt(4 * index)
		}
		compressedInts
	}

	fun dummyKimSprite() = KimSprite(
		data = DEFAULT_KIM3_DATA,
		version = 3,
		importName = "",
	)

	fun dummyBcSprite(): BcSprite {
		val sprite = BcSprite(
			width = 1, height = 1, version = 0, clamped = false, artificialOffset = 0, importName = ""
		)
		sprite.data = ByteArray(4)
		return sprite
	}
}
