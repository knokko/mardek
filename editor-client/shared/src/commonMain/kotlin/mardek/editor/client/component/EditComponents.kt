package mardek.editor.client.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.sprite.BcSprite
import mardek.editor.client.audio.EditorAudioPlayer
import mardek.editor.client.component.audio.BitserSoundEdit
import mardek.editor.client.component.sprite.BitserBcSpriteEdit
import mardek.editor.client.component.input.BitserBigTextField
import mardek.editor.client.component.input.BitserCheckbox
import mardek.editor.client.component.input.BitserColorFields
import mardek.editor.client.component.input.BitserDurationField
import mardek.editor.client.component.input.BitserEnumDropdown
import mardek.editor.client.component.input.BitserFloatField
import mardek.editor.client.component.input.BitserIntField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.component.sprite.BitserKimSpriteEdit
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.InlineFlatStructListOverview
import mardek.editor.client.template.InlineStructListOverview
import mardek.editor.client.template.ReferenceCollectionOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.client.util.BcSpriteCoder
import mardek.editor.view.audio.SoundEffectView

object EditComponents {

	@Composable
	fun HeaderRow(header: String) {
		Row(modifier = Modifier.padding(top = 25.dp)) { Text(header, fontWeight = FontWeight.Bold, fontSize = 1.4.em) }
	}

	@Composable
	fun FieldRow(label: String, suffix: String, inputField: @Composable () -> Unit) {
		Row {
			Column(modifier = Modifier.align(Alignment.CenterVertically)) { Text("$label: ", fontSize = 1.05.em) }
			Column(modifier = Modifier.align(Alignment.CenterVertically)) { inputField() }
			if (suffix.isNotEmpty()) {
				Column(modifier = Modifier.align(Alignment.CenterVertically)) { Text(suffix, fontSize = 1.05.em) }
			}
		}
	}

	@Composable
	fun TextFieldRow(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp, suffix: String = ""
	) = FieldRow(label, suffix) {
		BitserTextField(structInstance.getSimpleField(null, fieldName), width)
	}

	@Composable
	fun IntFieldRow(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp, suffix: String = ""
	) = FieldRow(label, suffix) {
		BitserIntField(structInstance.getSimpleField(null, fieldName), width)
	}

	@Composable
	fun FloatFieldRow(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp, suffix: String = ""
	) = FieldRow(label, suffix) {
		BitserFloatField(structInstance.getSimpleField(null, fieldName), width)
	}

	@Composable
	fun TextAreaRows(structInstance: BitClientStruct, fieldName: String, label: String, width: Dp, height: Dp) {
		Row { Text("$label:", fontSize = 1.05.em) }
		Row { BitserBigTextField(structInstance.getSimpleField(null, fieldName), width, height) }
	}

	@Composable
	fun <T> ReferenceDropdownRow(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp,
		sourceStruct: BitClientStruct, sourceFieldName: String, sourceView: BitStructListConnectionView<T>,
		suffix: String = "", createText: (T) -> String,
	) = FieldRow(label, suffix) {
		BitserReferenceDropdown(
			structInstance.getStructReferenceField(null, fieldName),
			sourceStruct, null, sourceFieldName, sourceView, width, createText,
		)
	}

	@Composable
	fun <T: Enum<T>> EnumDropdownRow(
		structInstance: BitClientStruct, fieldName: String, label: String, enumClass: Class<T>, width: Dp,
	) = FieldRow(label, "") {
		BitserEnumDropdown(structInstance.getSimpleField(null, fieldName), enumClass, width)
	}

	@Composable
	fun CheckboxRow(
		structInstance: BitClientStruct, fieldName: String, label: String
	) = FieldRow(label, "") {
		BitserCheckbox(structInstance.getSimpleField(null, fieldName))
	}

	@Composable
	fun ColorFieldsRow(
		structInstance: BitClientStruct, fieldName: String, label: String
	) = FieldRow(label, "") {
		BitserColorFields(structInstance.getSimpleField(null, fieldName))
	}

	@Composable
	fun KimSpriteRow(
		structInstance: BitClientStruct, fieldName: String, label: String
	) = FieldRow(label, "") {
		BitserKimSpriteEdit(structInstance.getSimpleField(null, fieldName), label)
	}

	@Composable
	fun BcSpriteRow(
		structInstance: BitClientStruct, fieldName: String, label: String, previewSize: Dp, coder: BcSpriteCoder
	) = FieldRow(label, "") {
		val field = structInstance.getSimpleField<BcSprite>(null, fieldName)
		BitserBcSpriteEdit(field, label, previewSize, coder)
	}

	@Composable
	fun SoundEffectRow(
		parentStruct: BitClientStruct, fieldName: String, label: String, player: EditorAudioPlayer
	) = FieldRow(label, "") {
		val mutateScope = rememberCoroutineScope()
		var childStruct by remember { mutableStateOf<BitClientStruct?>(null) }

		childStruct?.let { finalChildStruct ->
			Row {
				BitserSoundEdit(finalChildStruct.getSimpleField(null, "oggData"), player)
				InlineStructsSaveButton(arrayOf(finalChildStruct))
			}
		}
		ChildStruct(mutateScope, parentStruct, null, fieldName, SoundEffectView.dataOnly) {
			childStruct = it
		}
	}

	@Composable
	fun DurationFieldRow(parentStruct: BitClientStruct, fieldName: String, label: String) = FieldRow(label, "") {
		BitserDurationField(parentStruct.getSimpleField(null, fieldName))
	}

	@Composable
	fun RadioButtonsRow(label: String, options: Array<Pair<String, () -> Unit>>, selectedIndex: Int) = FieldRow(label, "") {
		Row(modifier = Modifier.selectableGroup()) {
			fun columnModifier(isSelected: Boolean, onClick: () -> Unit): Modifier {
				return Modifier.background(if (isSelected) Color.Green else Color.Gray).selectable(
					selected = isSelected,
					onClick = { if (!isSelected) onClick() },
					enabled = !isSelected,
				).align(Alignment.CenterVertically)
			}

			for ((index, optionPair) in options.withIndex()) {
				val (optionText, clickOption) = optionPair
				Column(modifier = columnModifier(selectedIndex == index, clickOption)) {
					Row(modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 15.dp, vertical = 5.dp)) {
						Text(optionText, fontSize = 1.1.em)
					}
				}
			}
		}
	}

	@Composable
	fun <T> InlineStructList(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp,
		view: BitStructListConnectionView<T>, constructor: (list: BitClientStructList<T>) -> InlineStructListOverview<T>
	) {
		Row { Text("$label: ", fontSize = 1.05.em) }
		Row(modifier = Modifier.padding(start = 30.dp).border(2.dp, Color.Gray).width(width)) {
			StructListOverview.ComposeFromParent(structInstance, fieldName, view, constructor)
		}
	}

	@Composable
	fun <T> InlineFlatStructList(
		structInstance: BitClientStruct, fieldName: String, label: String, width: Dp,
		view: BitStructListConnectionView<T>, constructor: (list: BitClientStructList<T>) -> InlineFlatStructListOverview<T>
	) {
		Row { Text("$label: ", fontSize = 1.05.em) }
		Row(modifier = Modifier.padding(start = 30.dp).border(2.dp, Color.Gray).width(width)) {
			FlatStructListOverview.ComposeFromParent(structInstance, fieldName, view, constructor)
		}
	}

	@Composable
	fun <T> InlineReferenceCollection(
		structInstance: BitClientStruct, fieldName: String, label: String,
		width: Dp, view: BitReferenceCollectionConnectionView,
		constructor: (collection: BitClientReferenceCollection<T>) -> ReferenceCollectionOverview<T>,
	) {
		Row { Text("$label: ", fontSize = 1.05.em) }
		Row(modifier = Modifier.padding(start = 30.dp).border(2.dp, Color.Gray).width(width)) {
			ReferenceCollectionOverview.ComposeFromParent(structInstance, fieldName, view, constructor)
		}
	}

	@Composable
	fun OptionalChildStruct(
		parent: BitClientStruct, fieldName: String, label: String, toggleOperation: BitStructOperation,
		childView: BitStructConnectionView, child: BitClientStruct?, setChild: (BitClientStruct?) -> Unit,
		renderChildViews: @Composable (BitClientStruct) -> Unit,
	) {
		val mutateScope = rememberCoroutineScope()

		var finishedLoading by remember { mutableStateOf(false) }

		if (finishedLoading) {
			Row {
				Column(modifier = Modifier.align(Alignment.CenterVertically)) {
					Text(label, fontSize = 1.05.em)
				}
				Checkbox(checked = child != null, onCheckedChange = {
					parent.executeOperation(toggleOperation) { _, _ ->}
				})
			}
			if (child != null) {
				Column(modifier = Modifier.padding(start = 20.dp)) {
					renderChildViews(child)
				}
			}
		}

		ChildStruct(
			mutateScope, parent,
			null, fieldName,
			childView,
		) { newChild ->
			setChild(newChild)
			finishedLoading = true
		}
	}
}
