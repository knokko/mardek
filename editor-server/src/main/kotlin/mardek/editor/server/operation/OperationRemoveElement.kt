package mardek.editor.server.operation

import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructController
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream

class OperationRemoveElement<T>: BitServerStructListOperation<T> {

	private var controllerID = -1L

	override fun readRequestData(fromClient: BitInputStream) {
		controllerID = IntegerBitser.decodeVariableIntegerUsingTerminatorBits(
			0L, Long.MAX_VALUE, fromClient
		)
	}

	override fun execute(
		controller: BitServerStructListController<T>,
		context: BitServerContext
	) {
		synchronized(controller) {
			val elementController = context.controllerMapping.getControllerByIdOrNull(controllerID)
			val element = (elementController as BitServerStructController<*>).structInstance
			if (controller.structList.remove(element)) {
				controller.refreshClientConnections()
			}
		}
	}
}
