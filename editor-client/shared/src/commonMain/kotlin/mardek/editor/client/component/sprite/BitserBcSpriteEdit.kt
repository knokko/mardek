package mardek.editor.client.component.sprite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch
import mardek.content.sprite.BcSprite
import mardek.editor.client.util.BcSpriteCoder
import mardek.editor.client.util.NativeFilePicker
import org.lwjgl.stb.STBImage.stbi_load
import org.lwjgl.system.MemoryStack.stackPush
import kotlin.use

@Composable
fun BitserBcSpriteEdit(
	field: BitClientSimpleFlatField<BcSprite>, description: String, previewSize: Dp, coder: BcSpriteCoder
) {
	val mutateScope = rememberCoroutineScope()
	var currentSprite by remember { mutableStateOf<BcSprite?>(null) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var newSprite by remember { mutableStateOf<BcSprite?>(null) }

	val rememberSprite = currentSprite
	Row {
		if (rememberSprite != null) {
			Column(modifier = Modifier.align(Alignment.CenterVertically)) {
				ShowBcSprite(coder, rememberSprite, Modifier.size(previewSize), description)
			}
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Button(
				onClick = { field.set(null) },
				enabled = field.isOptional && rememberSprite != null && changeState != BitClientChangeState.UNINITIALIZED,
			) { Text("Clear") }
			Button(
				onClick = { field.resetToServer() },
				enabled = changeState == BitClientChangeState.MODIFIED,
			) { Text("Reset") }
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Button(
				enabled = changeState != BitClientChangeState.UNINITIALIZED,
				onClick = { mutateScope.launch {
					val imageFile = NativeFilePicker.openImageDialog() ?: return@launch

					stackPush().use { stack ->
						val pWidth = stack.callocInt(1)
						val pHeight = stack.callocInt(1)
						val pChannels = stack.callocInt(1)

						val imagePixelsBuffer = stbi_load(
							imageFile.path, pWidth, pHeight,
							pChannels, 4,
						)
						if (imagePixelsBuffer == null) return@launch

						val imagePixelsArray = ByteArray(imagePixelsBuffer.capacity())
						imagePixelsBuffer.get(imagePixelsArray)

						val nextSprite = BcSprite(
							width = pWidth.get(), height = pHeight.get(),
							version = 0, clamped = false, artificialOffset = 0, importName = ""
						)
						nextSprite.data = imagePixelsArray
						newSprite = nextSprite
					}
				} }
			) {
				Text("Pick file...")
			}
		}
	}

	val rememberNewSprite = newSprite
	if (rememberNewSprite != null) {
		Dialog(onDismissRequest = { newSprite = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
			Card(modifier = Modifier.width(1200.dp).height(500.dp)) {
				Column {
					Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
						Text("Choose image format", fontWeight = FontWeight.Bold, fontSize = 1.1.em)
					}
					Row(modifier = Modifier.padding(top = 50.dp)) {
						val spriteModifier = Modifier.size(previewSize)
						val columnModifier = Modifier.padding(10.dp)
						Column(modifier = columnModifier) {
							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								ShowBcSprite(coder, rememberNewSprite, spriteModifier, "Uncompressed preview")
							}
							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								Button(
									onClick = {
										field.set(rememberNewSprite)
										mutateScope.launch { newSprite = null }
									},
								) { Text("Uncompressed: ${rememberNewSprite.data!!.size / 1024} KB") }
							}
						}

						Column(modifier = columnModifier) {
							var bc7Sprite by remember { mutableStateOf<BcSprite?>(null) }
							val finalBc7Sprite = bc7Sprite
							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								if (finalBc7Sprite != null) {
									ShowBcSprite(coder, finalBc7Sprite, spriteModifier, "BC7 preview")
								}
							}

							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								Button(
									onClick = {
										field.set(finalBc7Sprite!!)
										mutateScope.launch { newSprite = null }
									},
									enabled = finalBc7Sprite != null,
								) {
									Text("BC7${if (finalBc7Sprite == null) "" else ": ${finalBc7Sprite.data!!.size / 1024} KB"}")
								}
							}

							LaunchedEffect(rememberNewSprite) {
								val encodedBc7Sprite = coder.encodeBC7(rememberNewSprite)
								mutateScope.launch { bc7Sprite = encodedBc7Sprite }
							}
						}

						Column(modifier = columnModifier) {
							var bc1Sprite by remember { mutableStateOf<BcSprite?>(null) }
							val finalBc1Sprite = bc1Sprite
							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								if (finalBc1Sprite != null) {
									ShowBcSprite(coder, finalBc1Sprite, spriteModifier, "BC1 preview")
								}
							}
							Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
								Button(
									onClick = {
										field.set(finalBc1Sprite!!)
										mutateScope.launch { newSprite = null }
									},
									enabled = finalBc1Sprite != null,
								) {
									Text("BC1${if (finalBc1Sprite == null) "" else " ${finalBc1Sprite.data!!.size / 1024} KB"}")
								}
							}

							LaunchedEffect(rememberNewSprite) {
								val encodedBc1Sprite = coder.encodeBC1(rememberNewSprite)
								mutateScope.launch { bc1Sprite = encodedBc1Sprite }
							}
						}
					}
				}
			}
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
