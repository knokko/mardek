package mardek.editor.client.component.sprite

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeImageBitmap
import mardek.content.sprite.BcSprite
import mardek.editor.client.util.BcSpriteCoder
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo

@Composable
fun ShowBcSprite(coder: BcSpriteCoder, sprite: BcSprite, modifier: Modifier, description: String) {
	val bitmap = Bitmap()
	bitmap.allocPixels(ImageInfo(sprite.width, sprite.height, ColorType.RGBA_8888, ColorAlphaType.UNPREMUL))

	var imageBitmap by remember { mutableStateOf(bitmap.asComposeImageBitmap()) }

	Image(
		bitmap = imageBitmap,
		contentDescription = description,
		modifier = modifier,
	)

	LaunchedEffect(sprite) {
		if (sprite.version == 0) {
			bitmap.installPixels(sprite.data!!)
			imageBitmap = bitmap.asComposeImageBitmap()
		}

		if (sprite.version == 1 || sprite.version == 4 || sprite.version == 7) {
			bitmap.installPixels(coder.sample(sprite))
			imageBitmap = bitmap.asComposeImageBitmap()
		}
	}
}
