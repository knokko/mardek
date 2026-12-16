package mardek.editor.client.component.sprite

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asComposeImageBitmap
import com.github.knokko.boiler.utilities.ColorPacker.alpha
import com.github.knokko.boiler.utilities.ColorPacker.blue
import com.github.knokko.boiler.utilities.ColorPacker.green
import com.github.knokko.boiler.utilities.ColorPacker.red
import com.github.knokko.compressor.Kim1Decompressor
import com.github.knokko.compressor.Kim3Decompressor
import mardek.content.sprite.KimSprite
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo
import java.nio.ByteBuffer

@Composable
fun ShowKimSprite(sprite: KimSprite, modifier: Modifier, description: String) {
	val bitmap = Bitmap()
	bitmap.allocPixels(ImageInfo(sprite.width, sprite.height, ColorType.RGBA_8888, ColorAlphaType.UNPREMUL))

	var imageBitmap by remember { mutableStateOf(bitmap.asComposeImageBitmap()) }

	Image(
		bitmap = imageBitmap,
		contentDescription = description,
		modifier = modifier,
		filterQuality = FilterQuality.None,
	)

	LaunchedEffect(sprite) {
		val compressedBuffer = ByteBuffer.allocate(4 * sprite.data!!.size)
		for (element in sprite.data!!) {
			compressedBuffer.putInt(element)
		}
		compressedBuffer.flip()

		val decompressedArray = ByteArray(4 * sprite.width * sprite.height)

		if (sprite.version == 1) {
			val decompressor = Kim1Decompressor(compressedBuffer)
			var decompressedIndex = 0
			for (y in 0 until sprite.height) {
				for (x in 0 until sprite.width) {
					val color = decompressor.getColor(x, y)
					decompressedArray[decompressedIndex++] = red(color)
					decompressedArray[decompressedIndex++] = green(color)
					decompressedArray[decompressedIndex++] = blue(color)
					decompressedArray[decompressedIndex++] = alpha(color)
				}
			}
		}

		if (sprite.version == 3) {
			val decompressor = Kim3Decompressor(compressedBuffer)
			var decompressedIndex = 0
			for (y in 0 until sprite.height) {
				for (x in 0 until sprite.width) {
					val color = decompressor.getColor(x, y)
					decompressedArray[decompressedIndex++] = red(color)
					decompressedArray[decompressedIndex++] = green(color)
					decompressedArray[decompressedIndex++] = blue(color)
					decompressedArray[decompressedIndex++] = alpha(color)
				}
			}
		}

		bitmap.installPixels(decompressedArray)
		imageBitmap = bitmap.asComposeImageBitmap()
	}
}
