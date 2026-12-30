package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import mardek.content.BITSER
import mardek.content.animation.CombatantSkeleton

object CombatantSkeletonView {

	val nameOnlyReference = BitStructConnectionView(
		1, BITSER.getProtocol(CombatantSkeleton::class.java)
	)
	val list: BitStructListConnectionView<CombatantSkeleton>

	init {
		nameOnlyReference.markSimpleField(
			null, "defineSpriteID", true, false
		)
		nameOnlyReference.finishRegistration()

		val flatSpriteID = BitFlatStructView(nameOnlyReference.protocol)
		flatSpriteID.markSimpleField(null, "defineSpriteID")
		flatSpriteID.finishRegistration()

		list = BitStructListConnectionView(1, flatSpriteID)
		list.addElementsView(nameOnlyReference) // TODO CHAP2 Replace with `full`, once `full` exists
		list.finishRegistration()
	}
}
