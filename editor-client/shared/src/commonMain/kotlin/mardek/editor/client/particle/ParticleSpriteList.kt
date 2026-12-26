package mardek.editor.client.particle

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import mardek.content.particle.ParticleSprite
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.ReferenceCollectionOverview
import mardek.editor.view.particle.ParticleSpriteView

class ParticleSpriteList(
	collection: BitClientReferenceCollection<ParticleSprite>,
	context: EditorClientContext,
) : ReferenceCollectionOverview<ParticleSprite>(collection) {

	override fun createSourceOptionText(option: ParticleSprite) = option.name

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(50.dp),
		) { sprite, _ ->
			ShowBcSprite(
				context.bcSpriteCoder,
				sprite.sprite,
				Modifier.size(40.dp).align(Alignment.CenterHorizontally),
				"Icon of ${sprite.name}",
			)
		})
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 25.dp),
		) { sprite, _ ->
			BitserText(sprite.name)
		})
		sources.add(Source(
			context.battleContent, null, "particleSprites",
			ParticleSpriteView.flatList,
		))
	}
}
