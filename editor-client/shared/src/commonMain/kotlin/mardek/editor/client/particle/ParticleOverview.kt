package mardek.editor.client.particle

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.particle.ParticleEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.particle.ParticleView

class ParticleOverview(
	list: BitClientStructList<ParticleEffect>,
	context: EditorClientContext,
) : FlatStructListOverview<ParticleEffect>(list, context) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 10.dp),
		) { particle, _ -> BitserText(particle.name) })

		editScreens.add(EditScreen(ParticleView.full, ::EditParticleComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleView.operationAdd) {} }) { Text("Add particle") }
		}
	}
}
