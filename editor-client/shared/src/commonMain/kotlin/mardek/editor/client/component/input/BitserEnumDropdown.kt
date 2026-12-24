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
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun <T : Enum<T>> BitserEnumDropdown(
	field: BitClientSimpleFlatField<T>,
	enumClass: Class<T>,
	width: Dp,
) {
	val mutateScope = rememberCoroutineScope()
	var selectedValue by remember { mutableStateOf<T?>(null) }
	val rememberSelectedValue = selectedValue
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	var expanded by remember { mutableStateOf(false) }
	val textFieldState = rememberTextFieldState()

	LaunchedEffect(rememberSelectedValue) {
		if (rememberSelectedValue == null) {
			textFieldState.edit { replace(0, length, "") }
		} else {
			textFieldState.edit { replace(0, length, rememberSelectedValue.toString()) }
		}
	}

	ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = {
		if (changeState != BitClientChangeState.UNINITIALIZED) expanded = it
	}, modifier = Modifier.padding(5.dp)) {
		OutlinedTextField(
			state = textFieldState,
			readOnly = true,
			lineLimits = TextFieldLineLimits.SingleLine,
			contentPadding = PaddingValues(horizontal = 5.dp),
			modifier = Modifier.menuAnchor(
				ExposedDropdownMenuAnchorType.PrimaryEditable, true
			).width(width).height(35.dp),
			textStyle = TextStyle(
				fontSize = 1.05.em,
				color = if (changeState == BitClientChangeState.MODIFIED) Color.Blue else Color.Unspecified
			),
			enabled = changeState != BitClientChangeState.UNINITIALIZED,
		)

		ExposedDropdownMenu(expanded = expanded, onDismissRequest = {
			expanded = false
		}) {
			if (field.isOptional) {
				DropdownMenuItem(
					text = { Text("nothing") },
					onClick = {
						expanded = false
						field.set(null)
					},
				)
			}

			for (option in enumClass.enumConstants) {
				DropdownMenuItem(
					text = { Text(option.toString()) },
					onClick = {
						expanded = false
						field.set(option)
					},
				)
			}
		}
	}

	DisposableEffect(field) {
		val selectedOptionSubscription = field.subscribe(true) { mutateScope.launch {
			selectedValue = it
			expanded = false
		} }
		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }

		onDispose {
			field.cancelSubscription(selectedOptionSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}
