package mardek.editor.client.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.Dialog
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.util.NativeFilePicker
import mardek.editor.view.ui.FontsView

@Composable
fun FontsTab(context: EditorClientContext) {
	val scrollState = rememberScrollState()
	Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
		EditComponents.HeaderRow("Fonts")
		for (fontName in FontsView.FONT_NAMES) FontRow(context, fontName)
	}
}

@Composable
private fun FontRow(context: EditorClientContext, fontName: String) {
	val mutateScope = rememberCoroutineScope()
	var font by remember { mutableStateOf<BitClientStruct?>(null) }
	var showPreview by remember { mutableStateOf(false) }

	font?.let {
		Row(modifier = Modifier.padding(top = 5.dp)) {
			Column(modifier = Modifier.align(Alignment.CenterVertically)) {
				Text("$fontName:", fontSize = 1.1.em)
			}
			FontComponent(it, this) { showPreview = true }
		}
	}

	ChildStruct(
		mutateScope, context.fonts,
		null, fontName, FontsView.writeOnlyFont
	) { font = it }

	if (showPreview) PreviewFont(context, fontName) { showPreview = false }
}

@Composable
private fun FontComponent(font: BitClientStruct, scope: RowScope, preview: () -> Unit) {
	val dataField = font.getSimpleField<ByteArray>(null, "data")
	val mutateScope = rememberCoroutineScope()
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }


	scope.run {
		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Button(onClick = preview) { Text("Preview") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Button(
				onClick = { mutateScope.launch {
					val fontFile = NativeFilePicker.openDialog(
						"TrueType Font", arrayOf("ttf", "otf")
					) ?: return@launch
					dataField.set(fontFile.readBytes())
				} }
			) { Text("Pick file...") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			println("Column changeState is $changeState")
			Button(
				onClick = { dataField.resetToServer() },
				enabled = changeState == BitClientChangeState.MODIFIED,
			) { Text("Reset") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			InlineStructsSaveButton(arrayOf(font))
		}
	}

	DisposableEffect(dataField) {
		val changeStateSubscription = dataField.subscribeChangeState { mutateScope.launch { changeState = it } }
		onDispose {
			dataField.cancelSubscription(changeStateSubscription)
		}
	}
}

@Composable
private fun PreviewFont(context: EditorClientContext, fontName: String, close: () -> Unit) {
	val mutateScope = rememberCoroutineScope()
	var font by remember { mutableStateOf<BitClientStruct?>(null) }

	font?.let {
		Dialog(onDismissRequest = close) {
			Card(modifier = Modifier.width(400.dp).height(200.dp)) {
				PreviewFontContent(fontName, it.getSimpleField(null, "data"))
			}
		}
	}

	ChildStruct(
		mutateScope, context.fonts,
		null, fontName, FontsView.readOnlyFont
	) { font = it }
}

@Composable
private fun PreviewFontContent(name: String, field: BitClientSimpleFlatField<ByteArray>) {
	val mutateScope = rememberCoroutineScope()
	var ttfBytes by remember { mutableStateOf<ByteArray?>(null) }
	val finalBytes = ttfBytes

	Text(
		"Preview $name ${if (finalBytes == null) "" else "(${finalBytes.size / 1024} KB)"}",
		fontSize = 1.1.em, fontWeight = FontWeight.Bold,
	)

	DisposableEffect(field) {
		val subscription = field.subscribe(false) { newData ->
			mutateScope.launch { ttfBytes = newData }
		}
		onDispose { field.cancelSubscription(subscription) }
	}
}
