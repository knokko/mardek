package mardek.editor.client.component.tracking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitStructListConnectionView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun <T> ChildStructList(
	mutateScope: CoroutineScope,
	parentStruct: BitClientStruct,
	declaringClass: Class<*>?,
	fieldName: String,
	view: BitStructListConnectionView<T>,
	callback: (BitClientStructList<T>) -> Unit,
) {
	var currentList by remember { mutableStateOf<BitClientStructList<T>?>(null) }
	DisposableEffect(parentStruct) {
		val listSubscription = parentStruct.subscribeStructList(declaringClass, fieldName, view) {
			mutateScope.launch {
				currentList?.close()
				currentList = it
				it.start()
				callback(it)
			}
		}
		onDispose {
			parentStruct.cancelStructListSubscription(declaringClass, fieldName, listSubscription)
			currentList?.close()
		}
	}
}

@Composable
fun TrackNestedStructListElements(structList: BitClientStructList<*>, callback: (LongArray) -> Unit) {
	DisposableEffect(structList) {
		val subscription = structList.subscribeNested(callback)
		onDispose { structList.cancelSubscription(subscription) }
	}
}

@Composable
fun <T> TrackFlatStructListElements(structList: BitClientStructList<T>, callback: (Array<T>, LongArray) -> Unit) {
	DisposableEffect(structList) {
		val subscription = structList.subscribeFlat(callback)
		onDispose { structList.cancelSubscription(subscription) }
	}
}
