package mardek.editor.client.component.sprite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import com.github.knokko.compressor.Kim1Compressor
import com.github.knokko.compressor.Kim3Compressor
import kotlinx.coroutines.launch
import mardek.content.sprite.KimSprite
import mardek.editor.client.util.NativeFilePicker
import org.lwjgl.stb.STBImage.stbi_load
import org.lwjgl.system.MemoryStack.stackPush
import java.nio.ByteBuffer

@Composable
fun BitserKimSpriteEdit(
	field: BitClientSimpleFlatField<KimSprite>, description: String
) {
	val mutateScope = rememberCoroutineScope()
	var currentSprite by remember { mutableStateOf<KimSprite?>(null) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var error by remember { mutableStateOf("") }

	val rememberSprite = currentSprite
	Row {
		if (rememberSprite != null) ShowKimSprite(rememberSprite, Modifier.size(96.dp).padding(10.dp), description)
		Column {
			Button(
				onClick = { field.set(null) },
				enabled = field.isOptional && rememberSprite != null && changeState != BitClientChangeState.UNINITIALIZED,
			) { Text("Clear") }
			Button(
				onClick = { field.resetToServer() },
				enabled = changeState == BitClientChangeState.MODIFIED,
			) { Text("Reset") }
		}
		Column {
			Button(
				enabled = changeState != BitClientChangeState.UNINITIALIZED,
				onClick = { mutateScope.launch {
					error = ""
					val imageFile = NativeFilePicker.openImageDialog() ?: return@launch

					stackPush().use { stack ->
						val pWidth = stack.callocInt(1)
						val pHeight = stack.callocInt(1)
						val pChannels = stack.callocInt(1)

						val imagePixels = stbi_load(
							imageFile.path, pWidth, pHeight,
							pChannels, 4,
						)

						try {
							val version = rememberSprite?.version ?: 3
							val compressedBytes = if (version == 1) {
								val compressor = Kim1Compressor(
									imagePixels, pWidth.get(), pHeight.get(), 4
								)

								val compressedBytes = ByteBuffer.allocate(4 * compressor.intSize)
								compressor.compress(compressedBytes)
								compressedBytes
							} else {
								val compressor = Kim3Compressor(
									imagePixels, pWidth.get(), pHeight.get()
								)

								val compressedBytes = ByteBuffer.allocate(4 * compressor.intSize)
								compressor.compress(compressedBytes)
								compressedBytes
							}

							val compressedInts = IntArray(compressedBytes.capacity() / 4) {
								compressedBytes.getInt(4 * it)
							}
							field.set(KimSprite(data = compressedInts, version = version, importName = ""))
						} catch (invalid: IllegalArgumentException) {
							error = invalid.message!!
						}
					}
				} }
			) {
				Text("Pick file...")
			}
			if (error.isNotBlank()) Text(error, color = Color.Red)
		}
	}

	DisposableEffect(field) {
		val spriteSubscription = field.subscribe(true) {
			mutateScope.launch { currentSprite = it }
		}

		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }
		onDispose {
			field.cancelSubscription(spriteSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}
