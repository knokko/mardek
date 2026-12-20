package mardek.editor.client.particle

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.particle.ParticleEmitter
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class ParticleEmitterOverview(
	list: BitClientStructList<ParticleEmitter>,
	private val context: EditorClientContext,
	private val goBack: () -> Unit,
) : FlatStructListOverview<ParticleEmitter>(list) {

	private lateinit var emitterControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(110.dp)
		) { emitter, _ -> ShowBcSprite(
			context.bcSpriteCoder, emitter.sprite.sprite,
			Modifier.width(100.dp), "Particle sprite"
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp)
		) { emitter, _ -> BitserText(emitter.sprite.name) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { emitterControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
			}
		})

		bottomButtons.add {
			Button(onClick = goBack) { Text("Back") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleEmitterView.operationAdd) {} }) { Text("Add emitter") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		emitterControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<ParticleEmitter>, controllerIDs: LongArray) {
		val controllerToEdit = this.emitterControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val particle = list.createConnectionToElement(controllerToEdit, ParticleEmitterView.emitter)
		EditEmitterComponent(particle, context) { emitterControllerToEdit.value = null }
	}
}
