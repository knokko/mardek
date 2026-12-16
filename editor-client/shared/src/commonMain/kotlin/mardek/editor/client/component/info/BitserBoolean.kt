package mardek.editor.client.component.info

import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable

@Composable
fun BitserBoolean(value: Boolean) {
	Checkbox(checked = value, onCheckedChange = null)
}
