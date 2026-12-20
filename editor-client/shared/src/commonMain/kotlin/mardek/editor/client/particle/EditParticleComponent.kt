package mardek.editor.client.particle

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.particle.ParticleEmitterView

@Composable
fun EditParticleComponent(particle: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	val mutateScope = rememberCoroutineScope()

	var showEmitters by remember { mutableStateOf(false) }
	var canSave by remember { mutableStateOf(false) }

	if (showEmitters) {
		FlatStructListOverview.ComposeFromParent(particle, "emitters", ParticleEmitterView.list) {
			ParticleEmitterOverview(it, context) { showEmitters = false }
		}
	} else {
		Column(modifier = Modifier.fillMaxHeight()) {
			Box(modifier = Modifier.weight(1f)) {
				Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
					EditComponents.TextFieldRow(particle, "name", "Name", 200.dp)
					EditComponents.DurationFieldRow(particle, "damageDelay", "Damage delay")
					EditComponents.ReferenceDropdownRow(
						particle, "initialSound", "Initial sound", 200.dp,
						context.audioContent, "effects", SoundEffectView.flatList
					) { it.flashName }
					EditComponents.ReferenceDropdownRow(
						particle, "damageSound", "Damage sound", 200.dp,
						context.audioContent, "effects", SoundEffectView.flatList
					) { it.flashName }
					// TODO BITSER quake
					// TODO BITSER extraSoundDelays
					// TODO BITSER inheritance
					Row {
						Button(
							onClick = { showEmitters = true },
							enabled = !canSave,
						) { Text("Emitters...") }
					}
				}
			}

			Row { DedicatedStructsSaveButtons(arrayOf(particle), goBack) }
		}
	}

	TrackStruct(particle)
	DisposableEffect(particle) {
		val subscription = particle.subscribeCanSave { mutateScope.launch { canSave = it } }
		onDispose { particle.cancelSubscription(subscription) }
	}
}
