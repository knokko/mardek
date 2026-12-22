package mardek.editor.client.component.input

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch
import java.lang.Float.parseFloat
import java.lang.Integer.parseInt
import java.lang.Long.parseLong
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.DurationUnit

@Composable
private fun <T> BitserEditField(
	field: BitClientSimpleFlatField<T>,
	modifier: Modifier,
	contentPadding: PaddingValues = PaddingValues(horizontal = 5.dp),
	isMultiline: Boolean = false,
	onChange: TextFieldBuffer.(MutableState<Boolean>) -> Unit,
	valueToString: (T) -> String = { it.toString() },
	stringToValue: (String) -> T?,
	suffix: String? = null,
) {
	val mutateScope = rememberCoroutineScope()
	val textFieldState = rememberTextFieldState()
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	val isValid = remember { mutableStateOf(true) }

	val textColor = if (isValid.value) {
		if (changeState == BitClientChangeState.MODIFIED) Color.Blue else Color.Unspecified
	} else Color.Red
	Row {
		OutlinedTextField(
			state = textFieldState,
			modifier = modifier,
			textStyle = TextStyle(
				fontSize = 1.05.em,
				color = textColor,
			),
			colors = OutlinedTextFieldDefaults.colors().copy(
				focusedIndicatorColor = textColor, unfocusedIndicatorColor = textColor
			),
			contentPadding = contentPadding,
			lineLimits = if (isMultiline) TextFieldLineLimits.MultiLine() else TextFieldLineLimits.SingleLine,
			inputTransformation = {
				if (this.toString().isEmpty() && field.isOptional) {
					isValid.value = field.set(null)
				} else {
					onChange(this, isValid)
				}
			},
			enabled = changeState != BitClientChangeState.UNINITIALIZED && field.canWrite(),
		)

		if (suffix != null) {
			Column(modifier = Modifier.align(Alignment.CenterVertically)) { Text(suffix) }
		}
	}

	DisposableEffect(field) {
		val valueSubscription = field.subscribe(true) {
			mutateScope.launch {
				if (it == null && field.isOptional) {
					textFieldState.clearText()
				} else {
					val stringValue = valueToString(it)
					if (stringValue != textFieldState.text) {
						val oldValue = stringToValue(textFieldState.text.toString())
						if (oldValue == null || oldValue != it) {
							textFieldState.edit { replace(0, length, stringValue) }
						}
					}
				}
			}
		}

		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }
		onDispose {
			field.cancelSubscription(valueSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}

private fun baseModifier(width: Dp? = null): Modifier {
	var modifier = Modifier.padding(5.dp).height(35.dp)
	if (width != null) modifier = modifier.width(width)
	return modifier
}

@Composable
fun BitserTextField(field: BitClientSimpleFlatField<String>, width: Dp? = null) = BitserEditField(
	field = field,
	modifier = baseModifier(width),
	onChange = { isValid -> isValid.value = field.set(this.toString()) },
	stringToValue = { it },
)

@Composable
fun BitserIntField(field: BitClientSimpleFlatField<Int>, width: Dp? = null) = BitserEditField(
	field = field,
	modifier = baseModifier(width),
	onChange = { isValid ->
		try {
			val intValue = parseInt(this.toString())
			isValid.value = field.set(intValue)
		} catch (_: NumberFormatException) {
			isValid.value = false
		}
	},
	stringToValue = {
		try {
			parseInt(it)
		} catch (_: NumberFormatException) {
			null
		}
	},
)

@Composable
fun BitserFloatField(field: BitClientSimpleFlatField<Float>, width: Dp? = null) = BitserEditField(
	field = field,
	modifier = baseModifier(width),
	onChange = { isValid ->
		try {
			val floatValue = parseFloat(this.toString())
			isValid.value = field.set(floatValue)
		} catch (_: NumberFormatException) {
			isValid.value = false
		}
	},
	stringToValue = {
		try {
			parseFloat(it)
		} catch (_: NumberFormatException) {
			null
		}
	},
)

@Composable
fun BitserDurationField(field: BitClientSimpleFlatField<Long>) = BitserEditField(
	field = field,
	modifier = baseModifier(70.dp),
	onChange = { isValid ->
		try {
			val milliseconds = parseLong(this.toString())
			isValid.value = field.set(milliseconds.milliseconds.inWholeNanoseconds)
		} catch (_: NumberFormatException) {
			isValid.value = false
		}
	},
	valueToString = { it.nanoseconds.toDouble(DurationUnit.MILLISECONDS).roundToLong().toString() },
	stringToValue = {
		try {
			val milliseconds = parseLong(it)
			milliseconds.milliseconds.inWholeNanoseconds
		} catch (_: NumberFormatException) {
			null
		}
	},
	suffix = "ms",
)

@Composable
fun BitserBigTextField(field: BitClientSimpleFlatField<String>, width: Dp, height: Dp) = BitserEditField(
	field = field,
	modifier = Modifier.padding(start = 10.dp, bottom = 10.dp, top = 10.dp, end = 30.dp).width(width).height(height),
	contentPadding = PaddingValues(5.dp),
	isMultiline = true,
	onChange = { isValid -> isValid.value = field.set(this.toString()) },
	stringToValue = { it },
)
