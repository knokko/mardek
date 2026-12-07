package mardek.editor.client.component.input

import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.github.knokko.bitser.connection.BitClientChangeState
import com.github.knokko.bitser.connection.BitClientSimpleFlatField
import kotlinx.coroutines.launch

@Composable
fun BitserCheckbox(field: BitClientSimpleFlatField<Boolean>) {
	val mutateScope = rememberCoroutineScope()
	var checked by remember { mutableStateOf(false) }
	var changeState by remember { mutableStateOf(BitClientChangeState.UNINITIALIZED) }

	Checkbox(
		checked = checked,
		onCheckedChange = { field.set(it) },
		enabled = changeState != BitClientChangeState.UNINITIALIZED,
		colors = if (changeState == BitClientChangeState.MODIFIED) {
			CheckboxDefaults.colors().copy(
				checkedBorderColor = Color.Cyan,
				uncheckedBorderColor = Color.Cyan,
			)
		} else CheckboxDefaults.colors(),
	)

	DisposableEffect(field) {
		val valueSubscription = field.subscribe(true) {
			mutateScope.launch { checked = it }
		}

		val changeStateSubscription = field.subscribeChangeState { mutateScope.launch { changeState = it } }
		onDispose {
			field.cancelSubscription(valueSubscription)
			field.cancelSubscription(changeStateSubscription)
		}
	}
}
