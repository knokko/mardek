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
fun StructReference(
	mutateScope: CoroutineScope, parentStruct: BitClientStruct,
	declaringClass: Class<*>?, fieldName: String, view: BitStructConnectionView, callback: (BitClientStruct) -> Unit
) {
	var currentReference by remember { mutableStateOf<BitClientStruct?>(null) }

	DisposableEffect(parentStruct) {
		val referenceField = parentStruct.getStructReferenceField(declaringClass, fieldName)
		val childSubscription = referenceField.subscribe(false) {
			mutateScope.launch {
				currentReference?.close()
				val newReference = referenceField.createConnectionToReference(it, view)
				currentReference = newReference
				callback(newReference)
			}
		}
		onDispose {
			referenceField.cancelSubscription(childSubscription)
			currentReference?.close()
		}
	}
}
