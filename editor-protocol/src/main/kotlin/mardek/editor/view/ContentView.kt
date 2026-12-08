package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.Content
import mardek.editor.view.inventory.ItemsContentView
import mardek.editor.view.stats.StatsContentView

object ContentView {

	val content = BitStructConnectionView(1, BITSER.getProtocol(Content::class.java))

	init {
		content.markChildStructField(null, "stats", listOf(StatsContentView.statsContent), true)
		content.markChildStructField(null, "items", listOf(ItemsContentView.itemsContent), true)
		content.finishRegistration()
	}
}
