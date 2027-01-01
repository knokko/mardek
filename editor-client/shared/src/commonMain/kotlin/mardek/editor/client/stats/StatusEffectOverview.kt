package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.StatusEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserBoolean
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.stats.StatusEffectView

class StatusEffectOverview(
	list: BitClientStructList<StatusEffect>,
	context: EditorClientContext,
) : FlatStructListOverview<StatusEffect>(list, context) {

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(90.dp)
		) { effect, _ -> ShowBcSprite(
			context.bcSpriteCoder, effect.icon,
			Modifier.size(64.dp).padding(start = 10.dp), "Icon of ${effect.name}",
		) })
		columns.add(Column(
			title = "Abbreviation",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { effect, _ -> BitserText(effect.abbreviation) })

		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { effect, _ -> BitserText(effect.name) })
		columns.add(Column(
			title = "Positive?",
			modifier = Modifier.width(100.dp).padding(horizontal = 10.dp),
		) { effect, _ -> BitserBoolean(effect.isPositive) })

		editScreens.add(EditScreen(StatusEffectView.full, ::EditStatusEffectComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(StatusEffectView.operationAdd) {} }) { Text("Add new") }
		}
	}
}
