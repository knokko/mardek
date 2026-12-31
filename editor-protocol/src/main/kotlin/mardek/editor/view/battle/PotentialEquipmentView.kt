package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.battle.PotentialEquipment

object PotentialEquipmentView {

	val full = BitStructConnectionView(
		1, BITSER.getProtocol(PotentialEquipment::class.java)
	)

	init {
		full.markStructListField(
			null, "entries",
			listOf(PotentialItemView.list), true,
		)
		full.finishRegistration()
	}
}
