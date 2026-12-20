package mardek.editor.client.particle

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.particle.ParticleSprite
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.sprite.BitserBcSpriteEdit
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.particle.ParticleSpriteView

class ParticleSpriteOverview(
	list: BitClientStructList<ParticleSprite>,
	context: EditorClientContext,
) : StructListOverview<ParticleSprite>(list) {

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(350.dp)
		) {
			BitserBcSpriteEdit(
				it.getSimpleField(null, "sprite"),
				description = "particle sprite", previewSize = 100.dp, coder = context.bcSpriteCoder
			)
		})
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(horizontal = 10.dp),
		) { BitserTextField(it.getSimpleField(null, "name")) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ParticleSpriteView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = ParticleSpriteView.full
}
