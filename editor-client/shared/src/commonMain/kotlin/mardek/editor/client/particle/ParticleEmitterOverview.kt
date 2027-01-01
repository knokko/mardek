package mardek.editor.client.particle

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.particle.ParticleEmitter
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.particle.ParticleEmitterView

class ParticleEmitterOverview(
	list: BitClientStructList<ParticleEmitter>,
	context: EditorClientContext,
	private val goBack: () -> Unit,
) : FlatStructListOverview<ParticleEmitter>(list, context) {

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

		editScreens.add(EditScreen(ParticleEmitterView.emitter, ::EditEmitterComponent))

		bottomButtons.add {
			Button(onClick = goBack) { Text("Back") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleEmitterView.operationAdd) {} }) { Text("Add emitter") }
		}
	}
}
