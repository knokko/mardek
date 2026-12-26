package mardek.editor.client.component.tracking


import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun <T> ChildReferenceCollection(
	mutateScope: CoroutineScope,
	parentStruct: BitClientStruct,
	declaringClass: Class<*>?,
	fieldName: String,
	view: BitReferenceCollectionConnectionView,
	callback: (BitClientReferenceCollection<T>) -> Unit,
) {
	var currentList by remember { mutableStateOf<BitClientReferenceCollection<T>?>(null) }
	DisposableEffect(parentStruct) {
		val listSubscription = parentStruct.subscribeReferenceCollection(declaringClass, fieldName, view) {
			mutateScope.launch {
				currentList?.close()
				currentList = it
				it.start()
				callback(it)
			}
		}
		onDispose {
			parentStruct.cancelReferenceCollectionSubscription(declaringClass, fieldName, listSubscription)
			currentList?.close()
		}
	}
}

@Composable
fun <T> TrackReferenceCollectionElements(
	referenceCollection: BitClientReferenceCollection<T>, callback: (Array<T>, LongArray) -> Unit
) {
	DisposableEffect(referenceCollection) {
		val subscription = referenceCollection.subscribe(callback)
		onDispose { referenceCollection.cancelSubscription(subscription) }
	}
}
