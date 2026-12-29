package mardek.editor.client.portrait

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.input.BitserCustomReferenceDropdown
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.portrait.PortraitInfoView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.ui.FontsView

@Composable
fun EditPortraitInfoComponent(portrait: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	var textStyle by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Portrait combinations")
				EditComponents.TextFieldRow(portrait, "flashName", "Name", 150.dp)
				EditComponents.TextFieldRow(portrait, "rootSkin", "Root skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "faceSkin", "Face skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "hairSkin", "Hair skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "eyeSkin", "Eye skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "eyeBrowSkin", "Eyebrow skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "mouthSkin", "Mouth skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "armorSkin", "Armor skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "robeSkin", "Robe skin", 150.dp)
				EditComponents.TextFieldRow(portrait, "faceMask", "Face mask", 150.dp)
				EditComponents.TextFieldRow(portrait, "ethnicitySkin", "Ethnicity skin", 150.dp)
				EditComponents.ReferenceDropdownRow(
					portrait, "elementalBackground", "Elemental background", 150.dp,
					context.statsContent, "elements", ElementView.flatList,
				) { it.properName }

				EditComponents.OptionalChildStruct(
					portrait, "voiceStyle", "Custom dialogue text style",
					PortraitInfoView.operationToggleVoiceStyle, PortraitInfoView.voiceStyle,
					textStyle, { textStyle = it }
				) { EditDialogueTextStyleComponent(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(portrait, textStyle), goBack) }
	}

	TrackStruct(portrait)
}

@Composable
private fun EditDialogueTextStyleComponent(style: BitClientStruct, context: EditorClientContext) {
	EditComponents.TextFieldRow(style, "name", "Name", 150.dp)
	EditComponents.FieldRow("Font", "") {
		val mutateScope = rememberCoroutineScope()
		val fontControllerIDs = remember { mutableStateMapOf<String, Long>() }
		for (fontName in FontsView.FONT_NAMES) {
			DisposableEffect(context.fonts) {
				val subscription = context.fonts.subscribeChildStructControllerID(null, fontName) {
					mutateScope.launch { fontControllerIDs[fontName] = it }
				}
				onDispose {
					context.fonts.cancelChildStructSubscription(null, fontName, subscription)
				}
			}
		}

		BitserCustomReferenceDropdown(
			field = style.getStructReferenceField(null, "font"),
			selectableControllerIDs = fontControllerIDs.entries.map { it.value }.toLongArray(),
			selectableOptions = fontControllerIDs.entries.map { it.key }.toTypedArray(),
			width = 150.dp,
		) { it }
	}
	EditComponents.ColorFieldsRow(style, "fillColor", "Text (fill) color")
	EditComponents.ColorFieldsRow(style, "strokeColor", "Text stroke color")
	EditComponents.FloatFieldRow(style, "strokeWidth", "Stroke width", 50.dp)
	EditComponents.FloatFieldRow(
		style, "strokeDistancePower", "Stroke distance power", 50.dp
	)
}
