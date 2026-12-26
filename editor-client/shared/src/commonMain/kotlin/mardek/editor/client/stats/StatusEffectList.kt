package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitReferenceCollectionView
import mardek.content.stats.StatusEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.ReferenceCollectionOverview
import mardek.editor.view.stats.StatusEffectView

class StatusEffectList(
	collection: BitReferenceCollectionView<StatusEffect>,
	context: EditorClientContext,
) : ReferenceCollectionOverview<StatusEffect>(collection) {

	override fun createSourceOptionText(option: StatusEffect) = option.name

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(50.dp),
		) { element, _ ->
			ShowBcSprite(
				context.bcSpriteCoder,
				element.icon,
				Modifier.size(40.dp).align(Alignment.CenterHorizontally),
				"Icon of ${element.name}",
			)
		})
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 25.dp),
		) { element, _ ->
			BitserText(element.name)
		})
		sources.add(Source(
			context.statsContent, null, "statusEffects",
			StatusEffectView.flatList,
		))
	}
}
