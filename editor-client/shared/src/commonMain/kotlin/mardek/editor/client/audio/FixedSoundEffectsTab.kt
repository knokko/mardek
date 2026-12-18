package mardek.editor.client.audio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.view.audio.BattleSoundEffectsView
import mardek.editor.view.audio.FixedSoundEffectsView
import mardek.editor.view.audio.UiSoundEffectsView

@Composable
fun FixedSoundEffectsTab(context: EditorClientContext) {
	val mutateScope = rememberCoroutineScope()
	var fixedSoundEffects by remember { mutableStateOf<BitClientStruct?>(null) }

	fixedSoundEffects?.let { FixedSoundEffectsTab(it, context) }

	ChildStruct(
		mutateScope, context.audioContent,
		null, "fixedEffects", FixedSoundEffectsView.view
	) {
		fixedSoundEffects = it
	}
}

@Composable
private fun FixedSoundEffectsTab(fixedSoundEffects: BitClientStruct, context: EditorClientContext) {
	val mutateScope = rememberCoroutineScope()
	val scrollState = rememberScrollState()
	var uiEffects by remember { mutableStateOf<BitClientStruct?>(null) }
	var battleEffects by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
		EditComponents.SoundEffectRow(
			fixedSoundEffects, "saveCrystal", "Save crystal", context.audioPlayer
		)
		EditComponents.SoundEffectRow(
			fixedSoundEffects, "openChest", "Open chest", context.audioPlayer
		)

		uiEffects?.let {
			EditComponents.HeaderRow("UI")
			for (fieldName in UiSoundEffectsView.NAMES) {
				EditComponents.SoundEffectRow(it, fieldName, fieldName, context.audioPlayer)
			}
		}
		battleEffects?.let {
			EditComponents.HeaderRow("Battle")
			for (fieldName in BattleSoundEffectsView.NAMES) {
				EditComponents.SoundEffectRow(it, fieldName, fieldName, context.audioPlayer)
			}
		}
	}

	ChildStruct(mutateScope, fixedSoundEffects, null, "ui", UiSoundEffectsView.view) {
		uiEffects = it
	}
	ChildStruct(mutateScope, fixedSoundEffects, null, "battle", BattleSoundEffectsView.view) {
		battleEffects = it
	}
}
