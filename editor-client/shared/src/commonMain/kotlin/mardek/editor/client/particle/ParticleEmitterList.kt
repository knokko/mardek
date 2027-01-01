package mardek.editor.client.particle

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.particle.ParticleEmitter
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.InlineFlatStructListOverview
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

class ParticleEmitterList(
	list: BitClientStructList<ParticleEmitter>,
	context: EditorClientContext,
) : InlineFlatStructListOverview<ParticleEmitter>(list, context) {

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
		rightButtons.add(RightButton(Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { // TODO BITSER Standardize delete buttons & use IconButton
				list.executeOperation(ParticleEmitterView.operationRemove) {
					IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
						controllerID, 0, Long.MAX_VALUE, it
					)
				}
			}) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete stat modifier")
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleEmitterView.operationAdd) {} }) { Text("Add emitter") }
		}
	}
}
