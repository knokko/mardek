package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.ContentWrapper

object EditorView {

	val root = BitStructConnectionView(1, BITSER.getProtocol(ContentWrapper::class.java))

	val operationSyncForExport: BitStructOperation

	init {
		root.markChildStructField(null, "content", listOf(ContentView.content), true)
		this.operationSyncForExport = root.addOperation()
		root.finishRegistration()
	}
}
