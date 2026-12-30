package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.animation.CombatantAnimations

object CombatantAnimationsView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(CombatantAnimations::class.java)
	)

	init {
		full.markStructReferenceField(
			null, "skeleton",
			listOf(CombatantSkeletonView.nameOnlyReference), true, true,
		)
		full.markSimpleField(null, "skin", true, true)
		full.markChildStructField(
			null, "rootMatrix",
			listOf(AnimationMatrixView.full), true,
		)
		full.finishRegistration()
	}
}
