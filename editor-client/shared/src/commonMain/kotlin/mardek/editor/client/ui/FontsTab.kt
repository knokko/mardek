package mardek.editor.client.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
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
		val dataField = it.getSimpleField<ByteArray>(null, "data")
		Row(modifier = Modifier.padding(top = 5.dp, start = 10.dp)) {
			Column(modifier = Modifier.align(Alignment.CenterVertically).width(150.dp)) {
				Text(fontName, fontSize = 1.1.em)
			}
			FontComponent(it, dataField, this) { showPreview = true }
		}
		if (showPreview) PreviewFont(context, fontName, dataField) { showPreview = false }
	}

	ChildStruct(
		mutateScope, context.fonts,
		null, fontName, FontsView.writeOnlyFont
	) { font = it }
}

@Composable
private fun FontComponent(font: BitClientStruct, dataField: BitClientSimpleFlatField<ByteArray>, scope: RowScope, preview: () -> Unit) {
	val mutateScope = rememberCoroutineScope()
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }

	scope.run {
		Column(modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 10.dp)) {
			Button(onClick = preview) { Text("Preview") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 10.dp)) {
			Button(
				onClick = { mutateScope.launch {
					val fontFile = NativeFilePicker.openDialog(
						"TrueType Font", arrayOf("ttf", "otf")
					) ?: return@launch
					dataField.set(fontFile.readBytes())
				} }
			) { Text("Pick file...") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 10.dp)) {
			Button(
				onClick = { dataField.resetToServer() },
				enabled = changeState == BitClientChangeState.MODIFIED,
			) { Text("Reset") }
		}
		Column(modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 10.dp)) {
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
private fun PreviewFont(
	context: EditorClientContext, fontName: String,
	localDataField: BitClientSimpleFlatField<ByteArray>, close: () -> Unit,
) {
	val mutateScope = rememberCoroutineScope()
	var font by remember { mutableStateOf<BitClientStruct?>(null) }

	font?.let {
		Dialog(onDismissRequest = close) {
			Card(modifier = Modifier.width(600.dp).height(200.dp)) {
				val remoteDataField = it.getSimpleField<ByteArray>(null, "data")
				PreviewFontContent(fontName, localDataField, remoteDataField)
			}
		}
	}

	ChildStruct(
		mutateScope, context.fonts,
		null, fontName, FontsView.readOnlyFont
	) { font = it }
}

@Composable
private fun PreviewFontContent(
	name: String, localField: BitClientSimpleFlatField<ByteArray>, remoteField: BitClientSimpleFlatField<ByteArray>
) {
	val mutateScope = rememberCoroutineScope()
	var localTtfBytes by remember { mutableStateOf<ByteArray?>(null) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var remoteTtfBytes by remember { mutableStateOf<ByteArray?>(null) }

	val bytesToPreview = when (changeState) {
		BitClientChangeState.MODIFIED -> localTtfBytes
		BitClientChangeState.UNINITIALIZED -> remoteTtfBytes
		BitClientChangeState.SAVING -> localTtfBytes
		BitClientChangeState.UP_TO_DATE -> remoteTtfBytes
	}

	Column(modifier = Modifier.fillMaxWidth()) {
		Row(modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 50.dp)) {
			Text(
				"Preview $name ${if (bytesToPreview == null) "" else "(${bytesToPreview.size / 1024} KB)"}",
				fontSize = 1.3.em, fontWeight = FontWeight.Bold,
			)
		}

		if (bytesToPreview != null) {
			val uniqueName = "$name ${bytesToPreview.contentHashCode()}"
			val font = Font(identity = uniqueName, data = bytesToPreview)
			val fontFamily = FontFamily(font)
			Row(modifier = Modifier.align(Alignment.CenterHorizontally).padding(5.dp)) {
				Text("MARDEK", fontSize = 1.2.em, fontFamily = fontFamily)
			}
			Row(modifier = Modifier.align(Alignment.CenterHorizontally).padding(5.dp)) {
				Text("The quick brown fox jumps over the lazy dog", fontSize = 1.2.em, fontFamily = fontFamily)
			}
		}
	}

	DisposableEffect(localField) {
		val subscription = localField.subscribe(true) { newData ->
			mutateScope.launch { localTtfBytes = newData }
		}
		val changeSubscription = localField.subscribeChangeState { newState ->
			mutateScope.launch { changeState = newState }
		}
		onDispose {
			localField.cancelSubscription(subscription)
			localField.cancelSubscription(changeSubscription)
		}
	}

	DisposableEffect(remoteField) {
		val subscription = remoteField.subscribe(false) { newData ->
			mutateScope.launch { remoteTtfBytes = newData }
		}
		onDispose { remoteField.cancelSubscription(subscription) }
	}
}
