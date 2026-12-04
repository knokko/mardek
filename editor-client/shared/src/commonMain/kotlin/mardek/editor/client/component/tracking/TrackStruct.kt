package mardek.editor.client.component.tracking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.github.knokko.bitser.connection.BitClientStruct

@Composable
fun TrackStruct(bitStruct: BitClientStruct) {
	DisposableEffect(bitStruct) {
		bitStruct.start()
		onDispose { bitStruct.close() }
	}
}
