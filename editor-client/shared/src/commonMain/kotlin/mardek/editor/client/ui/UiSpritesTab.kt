package mardek.editor.client.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mardek.content.ContentWrapper
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.view.ui.UiSpritesView

@Composable
fun SpritesTab(context: EditorClientContext) {
	val scrollState = rememberScrollState()
	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Special")
				EditComponents.KimSpriteRow(
					context.contentWrapper, "applicationIcon", "Application icon"
				)
				EditComponents.KimSpriteRow(
					context.contentWrapper, "pointerCursor", "Pointer/default cursor"
				)
				EditComponents.KimSpriteRow(
					context.contentWrapper, "inventoryCursor", "Inventory cursor"
				)
				EditComponents.KimSpriteRow(
					context.contentWrapper, "grabCursor", "Grab item cursor"
				)

				EditComponents.HeaderRow("Music player")
				val musicNames = ContentWrapper::class.java.declaredFields.filter {
					it.name.contains("music", ignoreCase = true)
				}.map { it.name }
				for (name in musicNames) {
					EditComponents.BcSpriteRow(
						context.contentWrapper, name, name,
						30.dp, context.bcSpriteCoder,
					)
				}

				EditComponents.HeaderRow("In-game UI")
				for (name in UiSpritesView.BC_SPRITE_NAMES) {
					EditComponents.BcSpriteRow(
						context.uiSprites, name, name,
						if (name == "titleScreenBackground") 300.dp else 30.dp, context.bcSpriteCoder,
					)
				}

				for (name in UiSpritesView.KIM_SPRITE_NAMES) {
					EditComponents.KimSpriteRow(context.uiSprites, name, name)
				}
			}
		}
		Row { DedicatedStructsSaveButtons(arrayOf(
			context.uiSprites, context.contentWrapper
		), null) }
	}
}
