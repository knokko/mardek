package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.animation.AnimationMatrix

object AnimationMatrixView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(AnimationMatrix::class.java))

	init {
		full.markAllSimpleFields(true, true)
		full.finishRegistration()
	}
}
