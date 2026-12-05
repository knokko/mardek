package mardek.editor.client.component.tracking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitStructConnectionView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ChildStruct(
	mutateScope: CoroutineScope, parentStruct: BitClientStruct,
	declaringClass: Class<*>?, fieldName: String, view: BitStructConnectionView, callback: (BitClientStruct?) -> Unit
) {
	var currentChild by remember { mutableStateOf<BitClientStruct?>(null) }
	DisposableEffect(parentStruct) {
		val childSubscription = parentStruct.subscribeChildStruct(declaringClass, fieldName, view) {
			mutateScope.launch {
				currentChild?.close()
				currentChild = it
				it?.start()
				callback(it)
			}
		}
		onDispose {
			parentStruct.cancelChildStructSubscription(declaringClass, fieldName, childSubscription)
			currentChild?.close()
		}
	}
}
