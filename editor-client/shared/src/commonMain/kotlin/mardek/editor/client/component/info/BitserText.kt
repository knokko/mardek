package mardek.editor.client.component.info

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

@Composable
fun BitserText(value: String) {
	Text(value, modifier = Modifier.padding(2.dp), fontSize = 1.05.em)
}
