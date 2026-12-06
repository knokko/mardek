package mardek.editor.client.component.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import com.github.knokko.boiler.utilities.ColorPacker.alpha
import com.github.knokko.boiler.utilities.ColorPacker.blue
import com.github.knokko.boiler.utilities.ColorPacker.green
import com.github.knokko.boiler.utilities.ColorPacker.red
import com.github.knokko.boiler.utilities.ColorPacker.rgba
import com.github.knokko.boiler.utilities.ColorPacker.unsigned
import kotlinx.coroutines.launch
import java.lang.Integer.parseInt

@Composable
private fun ColorComponentField(field: BitClientSimpleFlatField<Int>, extract: (Int) -> Byte, onChange: (Byte) -> Unit) {
	val mutateScope = rememberCoroutineScope()
	val textFieldState = rememberTextFieldState()
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }
	val isValid = remember { mutableStateOf(true) }

	OutlinedTextField(
		state = textFieldState,
		modifier = Modifier.padding(3.dp).width(35.dp).height(30.dp),
		textStyle = TextStyle(
			fontSize = 1.05.em,
			color = if (changeState == BitClientChangeState.MODIFIED) {
				if (isValid.value) Color.Blue else Color.Red
			} else Color.Unspecified
		),
		contentPadding = PaddingValues(horizontal = 3.dp),
		lineLimits = TextFieldLineLimits.SingleLine,
		inputTransformation = {
			val stringValue = this.toString()
			mutateScope.launch {
				try {
					val componentValue = parseInt(stringValue)
					if (componentValue in 0..255) {
						onChange(componentValue.toByte())
						isValid.value = true
					} else isValid.value = false
				} catch (_: NumberFormatException) {
					isValid.value = false
				}
			}
		},
		enabled = changeState != BitClientChangeState.UNINITIALIZED,
	)

	DisposableEffect(field) {
		val valueSubscription = field.subscribe(true) {
			mutateScope.launch {
				val stringValue = (unsigned(extract(it))).toString()
				if (stringValue != textFieldState.text) {
					textFieldState.edit { replace(0, length, stringValue) }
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

@Composable
fun BitserColorFields(field: BitClientSimpleFlatField<Int>) {
	val prefixFontSize = 1.05.em
	val mutateScope = rememberCoroutineScope()
	var oldColor by remember { mutableStateOf(0) }

	Row {
		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Text("R", fontSize = prefixFontSize, color = Color(100, 0, 0))
		}
		ColorComponentField(field, { red(it) }) { newRed ->
			field.set(rgba(newRed, green(oldColor), blue(oldColor), alpha(oldColor)))
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Text("G", fontSize = prefixFontSize, color = Color(0, 100, 0))
		}
		ColorComponentField(field, { green(it) }) { newGreen ->
			field.set(rgba(red(oldColor), newGreen, blue(oldColor), alpha(oldColor)))
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Text("B", fontSize = prefixFontSize, color = Color(0, 0, 100))
		}
		ColorComponentField(field, { blue(it) }) { newBlue ->
			field.set(rgba(red(oldColor), green(oldColor), newBlue, alpha(oldColor)))
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			Text("A", fontSize = prefixFontSize)
		}
		ColorComponentField(field, { alpha(it) }) { newAlpha ->
			field.set(rgba(red(oldColor), green(oldColor), blue(oldColor), newAlpha))
		}

		Column(modifier = Modifier.align(Alignment.CenterVertically)) {
			val composeColor = Color(
				unsigned(red(oldColor)),
				unsigned(green(oldColor)),
				unsigned(blue(oldColor)),
				unsigned(alpha(oldColor)),
			)
			Box(modifier = Modifier.height(30.dp).width(30.dp).background(composeColor))
		}
	}

	DisposableEffect(field) {
		val valueSubscription = field.subscribe(true) {
			mutateScope.launch { oldColor = it }
		}

		onDispose {
			field.cancelSubscription(valueSubscription)
		}
	}
}
