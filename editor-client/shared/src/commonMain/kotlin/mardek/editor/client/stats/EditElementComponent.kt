package mardek.editor.client.stats

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.stats.ElementView

@Composable
fun EditElementComponent(element: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Core properties")
				EditComponents.TextFieldRow(element, "properName", "Name", 200.dp)
				EditComponents.ReferenceDropdownRow(
					element, "weakAgainst", "Weak against", 100.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }
				EditComponents.ColorFieldsRow(element, "color", "Color")
				EditComponents.ColorFieldsRow(element, "damageColor", "Damage color")
				EditComponents.ColorFieldsRow(element, "chatLogColor", "Chat log color")

				EditComponents.HeaderRow("Core sprites")
				EditComponents.BcSpriteRow(element, "thickSprite", "Thick sprite", 64.dp, context.bcSpriteCoder)
				EditComponents.BcSpriteRow(element, "mediumSprite", "Medium sprite", 128.dp, context.bcSpriteCoder)
				EditComponents.BcSpriteRow(element, "thinSprite", "Thin sprite", 256.dp, context.bcSpriteCoder)

				EditComponents.HeaderRow("Combat sprites")
				EditComponents.BcSpriteRow(element, "swingEffect", "Swing effect", 64.dp, context.bcSpriteCoder)
				EditComponents.BcSpriteRow(element, "spellCastBackground", "Casting background", 128.dp, context.bcSpriteCoder)
				EditComponents.ReferenceDropdownRow(
					element, "spellCastEffect", "Spell cast particle effect",
					200.dp, context.battleContent, "particles", ParticleView.flatList
				) { it.name }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(element), goBack) }
	}

	TrackStruct(element)
}
