package mardek.editor.client.particle

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView

@Composable
fun EditParticleComponent(particle: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	var inheritance by remember { mutableStateOf<BitClientStruct?>(null) }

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
				// TODO CHAP3 quake
				// TODO CHAP3 extraSoundDelays
				EditComponents.OptionalChildStruct(
					particle, "inheritance", "Inheritance",
					ParticleView.operationToggleInheritance, ParticleView.inheritance,
					inheritance, { newInheritance -> inheritance = newInheritance },
				) { EditParticleInheritanceComponent(it, context)}
				EditComponents.InlineFlatStructList(
					particle, "emitters", "Emitters",
					500.dp, ParticleEmitterView.list,
				) { ParticleEmitterList(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(particle, inheritance), goBack) }
	}

	TrackStruct(particle)
}

@Composable
private fun EditParticleInheritanceComponent(inheritance: BitClientStruct, context: EditorClientContext) {
	EditComponents.ReferenceDropdownRow(
		inheritance, "parent", "Parent particle", 200.dp,
		context.battleContent, "particles", ParticleView.flatList
	) { it.name }
	EditComponents.InlineReferenceCollection(
		inheritance, "overrideSprites",
		"Override sprites: (or empty to NOT override any sprites)",
		400.dp, ParticleSpriteView.referenceList,
	) { ParticleSpriteList(it, context) }
}
