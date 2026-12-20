package mardek.editor.client.particle

import androidx.compose.foundation.layout.padding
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
import mardek.content.particle.ParticleEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.particle.ParticleView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class ParticleOverview(
	list: BitClientStructList<ParticleEffect>,
	private val context: EditorClientContext,
) : FlatStructListOverview<ParticleEffect>(list) {

	private lateinit var particleControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 10.dp),
		) { particle, _ -> BitserText(particle.name) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { particleControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = null)
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleView.operationAdd) {} }) { Text("Add particle") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		particleControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<ParticleEffect>, controllerIDs: LongArray) {
		val controllerToEdit = this.particleControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val particle = list.createConnectionToElement(controllerToEdit, ParticleView.full)
		EditParticleComponent(particle, context) { particleControllerToEdit.value = null }
	}
}
