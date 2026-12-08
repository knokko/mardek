package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.stats.CreatureType

object CreatureTypeView {

	val flatList: BitStructListConnectionView<CreatureType>
	val full = BitStructConnectionView(1, BITSER.getProtocol(CreatureType::class.java))
	val mainList: BitStructListConnectionView<CreatureType>

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(CreatureType::class.java)
	)

	val operationAdd: BitStructListOperation<CreatureType>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(CreatureType::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<CreatureType>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.markStructFieldAsFlat(null, "icon", true, true)
		full.finishRegistration()

		mainList = BitStructListConnectionView<CreatureType>(1, full.protocol, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()
	}
}