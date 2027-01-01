package mardek.editor.client.component.audio

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch
import mardek.editor.client.audio.EditorAudioPlayer
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.pause
import mardek.editor_client.shared.generated.resources.play
import org.jetbrains.compose.resources.painterResource

@Composable
fun BitserMusicButtons(field: BitClientSimpleFlatField<String>, player: EditorAudioPlayer) {
	val mutateScope = rememberCoroutineScope()
	var fileName by remember { mutableStateOf<String?>(null) }
	var audioHandle by remember { mutableStateOf<Int?>(null) }

	Row {
		IconButton(
			onClick = {
				if (audioHandle == null) audioHandle = player.getOrCreate(fileName!! + ".ogg")
				player.play(audioHandle!!)
			},
			enabled = fileName != null
		) {
			Icon(painterResource(Res.drawable.play), contentDescription = "Play")
		}

		IconButton(onClick = { player.stop() }) {
			Icon(painterResource(Res.drawable.pause), contentDescription = "Pause")
		}
	}

	DisposableEffect(field) {
		val subscription = field.subscribe(true) {
			mutateScope.launch {
				fileName = it
				audioHandle = null
			}
		}
		onDispose { field.cancelSubscription(subscription) }
	}
}
