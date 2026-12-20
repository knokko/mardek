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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.CoroutineScope
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleSpriteView

@Composable
fun EditEmitterComponent(emitter: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val mutateScope = rememberCoroutineScope()
	val scrollState = rememberScrollState()
	var transform by remember { mutableStateOf<BitClientStruct?>(null) }
	var waves by remember { mutableStateOf<BitClientStruct?>(null) }
	var spawn by remember { mutableStateOf<BitClientStruct?>(null) }
	var dynamics by remember { mutableStateOf<BitClientStruct?>(null) }
	var size by remember { mutableStateOf<BitClientStruct?>(null) }
	var opacity by remember { mutableStateOf<BitClientStruct?>(null) }
	var linearSpawn by remember { mutableStateOf<BitClientStruct?>(null) }
	var radialSpawn by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Base")
				EditComponents.ReferenceDropdownRow(
					emitter, "sprite", "Sprite", 200.dp,
					context.battleContent, "particleSprites", ParticleSpriteView.flatList
				) { it.name }
				EditComponents.DurationFieldRow(emitter, "lifeTime", "Maximum lifetime")
				EditComponents.CheckboxRow(emitter, "mirror", "Mirror X")

				transform?.let { TransformComponent(it) }
				waves?.let { WavesComponent(it, context) }
				spawn?.let { SpawnComponent(
					it, mutateScope, linearSpawn, radialSpawn,
					setLinear = { newLinear -> linearSpawn = newLinear },
					setRadial = { newRadial -> radialSpawn = newRadial },
				) }
				linearSpawn?.let { LinearSpawnComponent(it) }
				radialSpawn?.let { RadialSpawnComponent(it) }
				dynamics?.let { DynamicsComponent(it) }
				size?.let { SizeComponent(it) }
				opacity?.let { OpacityComponent(it) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(
			emitter, transform, waves, spawn, linearSpawn, radialSpawn, dynamics, size, opacity
		), goBack) }
	}

	TrackStruct(emitter)
	ChildStruct(
		mutateScope, emitter,
		null, "transform", ParticleEmitterView.transform
	) { transform = it }
	ChildStruct(
		mutateScope, emitter,
		null, "waves", ParticleEmitterView.waves
	) { waves = it }
	ChildStruct(
		mutateScope, emitter,
		null, "spawn", ParticleEmitterView.spawn
	) { spawn = it }
	ChildStruct(
		mutateScope, emitter,
		null, "dynamics", ParticleEmitterView.dynamics
	) { dynamics = it }
	ChildStruct(
		mutateScope, emitter,
		null, "size", ParticleEmitterView.size
	) { size = it }
	ChildStruct(
		mutateScope, emitter,
		null, "opacity", ParticleEmitterView.opacity
	) { opacity = it }
}

@Composable
private fun TransformComponent(transform: BitClientStruct) {
	EditComponents.HeaderRow("Transform")
	EditComponents.FloatFieldRow(transform, "x", "X", 75.dp)
	EditComponents.FloatFieldRow(transform, "y", "Y", 75.dp)
	EditComponents.FloatFieldRow(transform, "rotation", "Rotation", 75.dp, "degrees")
}

@Composable
private fun WavesComponent(waves: BitClientStruct, context: EditorClientContext) {
	EditComponents.HeaderRow("Waves")
	EditComponents.DurationFieldRow(waves, "delay", "Delay until first wave")
	EditComponents.ReferenceDropdownRow(
		waves, "delayedSound", "Sound after delay", 200.dp,
		context.audioContent, "effects", SoundEffectView.flatList
	) { it.flashName }
	EditComponents.DurationFieldRow(waves, "period", "Period")
	EditComponents.IntFieldRow(waves, "particlesPerWave", "Particle per wave", 50.dp)
	EditComponents.IntFieldRow(
		waves, "numRounds", "Number of waves", 50.dp,
		"(leave empty to keep spawning waves until the lifetime runs out)",
	)
}

@Composable
private fun SpawnComponent(
	spawn: BitClientStruct, mutateScope: CoroutineScope,
	linear: BitClientStruct?, radial: BitClientStruct?,
	setLinear: (BitClientStruct?) -> Unit, setRadial: (BitClientStruct?) -> Unit
) {
	EditComponents.HeaderRow("Spawn properties")
	EditComponents.FloatFieldRow(spawn, "baseX", "Base X", 75.dp)
	EditComponents.FloatFieldRow(spawn, "baseY", "Base Y", 75.dp)
	EditComponents.FloatFieldRow(spawn, "shiftX", "Shift X", 75.dp, "/s")
	EditComponents.FloatFieldRow(spawn, "shiftY", "Shift Y", 75.dp, "/s")
	EditComponents.FloatFieldRow(spawn, "variationX", "Variation X", 75.dp)
	EditComponents.FloatFieldRow(spawn, "variationY", "Variation Y", 75.dp)
	EditComponents.FloatFieldRow(spawn, "shiftVariationX", "Shift variation X", 75.dp, "/s")
	EditComponents.FloatFieldRow(spawn, "shiftVariationY", "Shift variation Y", 75.dp, "/s")
	EditComponents.FloatFieldRow(spawn, "rotation", "Rotation", 75.dp, "degrees")
	EditComponents.FloatFieldRow(spawn, "rotationVariation", "Rotation variation", 75.dp, "degrees")
	EditComponents.FloatFieldRow(spawn, "rotationMultiplier", "Rotation multiplier", 75.dp, "/s")
	EditComponents.RadioButtonsRow("Spawn type", arrayOf(
		Pair("Linear") { spawn.executeOperation(ParticleEmitterView.operationMakeLinear) { _, _ -> } },
		Pair("Radial") { spawn.executeOperation(ParticleEmitterView.operationMakeRadial) { _, _ -> } },
	), if (linear != null) 0 else if (radial != null) 1 else -1)

	ChildStruct(mutateScope, spawn, null, "linear", ParticleEmitterView.linearSpawn, setLinear)
	ChildStruct(mutateScope, spawn, null, "radial", ParticleEmitterView.radialSpawn, setRadial)
}

@Composable
private fun LinearSpawnComponent(linear: BitClientStruct) {
	EditComponents.HeaderRow("Linear spawn properties")
	EditComponents.FloatFieldRow(linear, "minVelocityX", "Minimum velocity X", 75.dp, "/s")
	EditComponents.FloatFieldRow(linear, "shiftMinVelocityX", "Shift minimum velocity X", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(linear, "maxVelocityX", "Maximum velocity X", 75.dp, "/s")
	EditComponents.FloatFieldRow(linear, "shiftMaxVelocityX", "Shift maximum velocity X", 75.dp, "/s^2")

	EditComponents.FloatFieldRow(linear, "minVelocityY", "Minimum velocity Y", 75.dp, "/s")
	EditComponents.FloatFieldRow(linear, "shiftMinVelocityY", "Shift minimum velocity Y", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(linear, "maxVelocityY", "Maximum velocity Y", 75.dp, "/s")
	EditComponents.FloatFieldRow(linear, "shiftMaxVelocityY", "Shift maximum velocity Y", 75.dp, "/s^2")
}

@Composable
private fun RadialSpawnComponent(radial: BitClientStruct) {
	EditComponents.HeaderRow("Radial spawn properties")
	EditComponents.FloatFieldRow(radial, "minRadius", "Minimum radius", 75.dp)
	EditComponents.FloatFieldRow(radial, "shiftMinRadius", "Shift minimum radius", 75.dp, "/s")
	EditComponents.FloatFieldRow(radial, "maxRadius", "Maximum radius", 75.dp)
	EditComponents.FloatFieldRow(radial, "shiftMaxRadius", "Shift maximum radius", 75.dp, "/s")

	EditComponents.FloatFieldRow(radial, "evenlySpaced", "Evenly spaced", 75.dp, "degrees")
	EditComponents.FloatFieldRow(radial, "shiftEvenlySpaced", "Shift evenly spaced", 75.dp, "degrees/s")
	EditComponents.CheckboxRow(radial, "rotateToMoveDirection", "Rotate towards move direction")

	EditComponents.FloatFieldRow(radial, "minVelocity", "Minimum velocity", 75.dp, "/s")
	EditComponents.FloatFieldRow(radial, "maxVelocity", "Maximum velocity", 75.dp, "/s")
}

@Composable
private fun DynamicsComponent(dynamics: BitClientStruct) {
	EditComponents.HeaderRow("Particle dynamics")
	EditComponents.FloatFieldRow(dynamics, "accelerationX", "Acceleration X", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(dynamics, "accelerationY", "Acceleration Y", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(dynamics, "shiftAccelerationX", "Shift acceleration X", 75.dp, "/s^3")
	EditComponents.FloatFieldRow(dynamics, "shiftAccelerationY", "Shift acceleration Y", 75.dp, "/s^3")

	EditComponents.FloatFieldRow(dynamics, "radialAcceleration", "Radial acceleration", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(dynamics, "velocityMultiplierX", "Multiply velocity X", 75.dp, "/s")
	EditComponents.FloatFieldRow(dynamics, "velocityMultiplierY", "Multiply velocity Y", 75.dp, "/s")
	EditComponents.FloatFieldRow(dynamics, "spin", "Spin", 75.dp, "degrees/s")
}

@Composable
private fun SizeComponent(size: BitClientStruct) {
	EditComponents.HeaderRow("Size")
	EditComponents.FloatFieldRow(size, "baseWidth", "Base width", 75.dp)
	EditComponents.FloatFieldRow(size, "baseHeight", "Base height", 75.dp)
	EditComponents.FloatFieldRow(size, "shiftWidth", "Shift base width", 75.dp, "/s")
	EditComponents.FloatFieldRow(size, "shiftHeight", "Shift base height", 75.dp, "/s")

	EditComponents.FloatFieldRow(size, "minSizeMultiplier", "Minimum size multiplier", 75.dp)
	EditComponents.FloatFieldRow(size, "maxSizeMultiplier", "Maximum size multiplier", 75.dp)
	EditComponents.FloatFieldRow(size, "growX", "Width multiplier", 75.dp, "/s")
	EditComponents.FloatFieldRow(size, "growY", "Height multiplier", 75.dp, "/s")
	EditComponents.FloatFieldRow(size, "dynamicGrowX", "Shift width multiplier", 75.dp, "/s^2")
	EditComponents.FloatFieldRow(size, "dynamicGrowY", "Shift height multiplier", 75.dp, "/s^2")
}

@Composable
private fun OpacityComponent(opacity: BitClientStruct) {
	EditComponents.HeaderRow("Opacity")
	EditComponents.FloatFieldRow(opacity, "initial", "Initial opacity", 50.dp, "(1.0 is fully opaque, larger is extra bright)")
	EditComponents.FloatFieldRow(opacity, "grow", "Grow opacity", 75.dp, "/s")
	EditComponents.FloatFieldRow(opacity, "limit", "Minimum or maximum opacity", 75.dp)
}
