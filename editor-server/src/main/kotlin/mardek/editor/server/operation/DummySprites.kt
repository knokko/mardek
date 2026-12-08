package mardek.editor.server.operation

import com.github.knokko.compressor.Kim3Compressor
import java.nio.ByteBuffer

object DummySprites {

	val DEFAULT_KIM3_DATA = run {
		val kimCompressor = Kim3Compressor(ByteBuffer.allocate(4), 1, 1)
		val compressedBytes = ByteBuffer.allocate(kimCompressor.intSize * 4)
		kimCompressor.compress(compressedBytes)

		val compressedInts = IntArray(kimCompressor.intSize)
		for (index in 0 until kimCompressor.intSize) {
			compressedInts[index] = compressedBytes.getInt(4 * index)
		}
		compressedInts
	}
}
