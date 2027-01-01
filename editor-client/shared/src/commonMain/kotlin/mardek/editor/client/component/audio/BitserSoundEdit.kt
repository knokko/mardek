package mardek.editor.client.component.audio


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch
import mardek.editor.client.audio.EditorAudioPlayer
import mardek.editor.client.util.NativeFilePicker
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.pause
import mardek.editor_client.shared.generated.resources.play
import org.jetbrains.compose.resources.painterResource

@Composable
fun BitserSoundEdit(
	field: BitClientSimpleFlatField<ByteArray>, player: EditorAudioPlayer
) {
	val mutateScope = rememberCoroutineScope()
	var currentBytes by remember { mutableStateOf<ByteArray?>(null) }
	var audioHandle by remember { mutableStateOf<Int?>(null) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var error by remember { mutableStateOf("") }

	val rememberBytes = currentBytes
	Row {
		Column {
			IconButton(
				onClick = {
					if (audioHandle == null) audioHandle = player.getOrCreate(rememberBytes!!)
					player.play(audioHandle!!)
				},
				enabled = rememberBytes != null,
			) {
				Icon(painterResource(Res.drawable.play), contentDescription = "Play")
			}

			IconButton(onClick = { player.stop() }) {
				Icon(painterResource(Res.drawable.pause), contentDescription = "Pause")
			}
		}
		Column {
			Button(
				onClick = { field.set(null) },
				enabled = field.isOptional && rememberBytes != null && changeState != BitClientChangeState.UNINITIALIZED,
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
					val audioFile = NativeFilePicker.openAudioDialog() ?: return@launch
					field.set(audioFile.readBytes())
				} }
			) {
				Text("Pick file...")
			}
			if (error.isNotBlank()) Text(error, color = Color.Red)
		}
	}

	DisposableEffect(field) {
		val bytesSubscription = field.subscribe(true) {
			mutateScope.launch {
				currentBytes = it
				audioHandle = null
			}
		}

		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }
		onDispose {
			field.cancelSubscription(bytesSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}
