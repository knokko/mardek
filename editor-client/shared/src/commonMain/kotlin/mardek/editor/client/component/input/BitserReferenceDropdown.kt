package mardek.editor.client.component.input

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitClientStructReferenceField
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.ConnectionHelper.INVALID_CONTROLLER_ID
import com.github.knokko.bitser.connection.ConnectionHelper.NULL_CONTROLLER_ID
import kotlinx.coroutines.launch
import mardek.editor.client.component.tracking.ChildStructList
import mardek.editor.client.component.tracking.TrackFlatStructListElements

@Composable
fun <T> BitserReferenceDropdown(
	field: BitClientStructReferenceField,
	sourceStruct: BitClientStruct,
	sourceClass: Class<*>?,
	sourceFieldName: String,
	sourceView: BitStructListConnectionView<T>,
	width: Dp,
	createText: (T) -> String,
) {
	val mutateScope = rememberCoroutineScope()
	var optionsList by remember { mutableStateOf<BitClientStructList<T>?>(null) }

	optionsList?.let { InnerBitserReferenceDropdown(field, it, width, createText) }

	ChildStructList(mutateScope, sourceStruct, sourceClass, sourceFieldName, sourceView) {
		optionsList = it
	}
}

@Composable
private fun <T> InnerBitserReferenceDropdown(
	field: BitClientStructReferenceField,
	optionList: BitClientStructList<T>,
	width: Dp,
	createText: (T) -> String,
) {
	val mutateScope = rememberCoroutineScope()
	var selectableControllerIDs by remember { mutableStateOf(LongArray(0)) }
	var selectableOptions by remember {
		@Suppress("UNCHECKED_CAST")
		mutableStateOf<Array<T>>(emptyArray<Any>() as Array<T>)
	}

	BitserCustomReferenceDropdown(field, selectableControllerIDs, selectableOptions, width, createText)

	TrackFlatStructListElements(optionList) { newOptions, newControllerIDs -> mutateScope.launch {
		selectableOptions = newOptions
		selectableControllerIDs = newControllerIDs
	} }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun <T> BitserCustomReferenceDropdown(
	field: BitClientStructReferenceField,
	selectableControllerIDs: LongArray,
	selectableOptions: Array<T>,
	width: Dp,
	createText: (T) -> String,
) {
	val mutateScope = rememberCoroutineScope()
	var selectedControllerID by remember { mutableStateOf(INVALID_CONTROLLER_ID) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var expanded by remember { mutableStateOf(false) }
	var filter by remember { mutableStateOf("") }

	val selectedIndex = selectableControllerIDs.indexOfFirst { it == selectedControllerID }
	val textFieldState = rememberTextFieldState()

	LaunchedEffect(selectedIndex, selectableOptions, selectedControllerID) {
		if (selectedIndex != -1) {
			textFieldState.edit { replace(0, length, createText(selectableOptions[selectedIndex])) }
		} else if (selectedControllerID == NULL_CONTROLLER_ID) {
			textFieldState.edit { replace(0, length, "") }
		}
	}

	ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = {
		if (changeState != BitClientChangeState.UNINITIALIZED) expanded = it
	}, modifier = Modifier.padding(5.dp)) {
		OutlinedTextField(
			state = textFieldState,
			readOnly = false,
			lineLimits = TextFieldLineLimits.SingleLine,
			contentPadding = PaddingValues(horizontal = 5.dp),
			modifier = Modifier.menuAnchor(
				ExposedDropdownMenuAnchorType.PrimaryEditable, true
			).width(width).height(35.dp),
			textStyle = TextStyle(
				fontSize = 1.05.em,
				color = if (changeState == BitClientChangeState.MODIFIED) Color.Blue else Color.Unspecified
			),
			inputTransformation = {
				filter = this.toString()
				expanded = true
			},
			enabled = changeState != BitClientChangeState.UNINITIALIZED,
		)

		ExposedDropdownMenu(expanded = expanded, onDismissRequest = {
			expanded = false
			filter = ""
			if (selectedIndex != -1) {
				textFieldState.edit { replace(0, length, createText(selectableOptions[selectedIndex])) }
			} else if (selectedControllerID == NULL_CONTROLLER_ID) {
				textFieldState.edit { replace(0, length, "") }
			}
		}) {
			if (field.isOptional) {
				DropdownMenuItem(
					text = { Text("nothing") },
					onClick = {
						expanded = false
						filter = ""
						field.set(NULL_CONTROLLER_ID)
					},
				)
			}
			for (index in selectableOptions.indices) {
				val item = selectableOptions[index]
				val itemText = createText(item)
				if (!itemText.contains(filter, ignoreCase = true)) continue
				val controllerID = selectableControllerIDs[index]
				DropdownMenuItem(
					text = { Text(itemText) },
					onClick = {
						expanded = false
						filter = ""
						field.set(controllerID)
					},
				)
			}
		}
	}

	DisposableEffect(field) {
		val selectedOptionSubscription = field.subscribe(true) { mutateScope.launch {
			selectedControllerID = it
			expanded = false
		} }
		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }

		onDispose {
			field.cancelSubscription(selectedOptionSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}
