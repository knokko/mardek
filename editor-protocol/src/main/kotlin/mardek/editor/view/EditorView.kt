package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.ContentWrapper
import mardek.content.sprite.BcSprite
import mardek.content.sprite.KimSprite

object EditorView {

	val root = BitStructConnectionView(1, BITSER.getProtocol(ContentWrapper::class.java))

	val operationSyncForExport: BitStructOperation

	init {
		root.markChildStructField(null, "content", listOf(ContentView.content), true)
		val allSpriteNames = ContentWrapper::class.java.declaredFields.filter {
			it.type == KimSprite::class.java || it.type == BcSprite::class.java
		}.map { it.name }
		for (name in allSpriteNames) {
			root.markStructFieldAsFlat(null, name, true, true)
		}
		this.operationSyncForExport = root.addOperation()
		root.finishRegistration()
	}
}
