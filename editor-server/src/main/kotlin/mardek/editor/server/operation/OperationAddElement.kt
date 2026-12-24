package mardek.editor.server.operation

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerControllerMapping
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream

abstract class OperationAddElement<T>: BitServerStructListOperation<T> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<T>,
		context: BitServerContext
	) {
		synchronized(controller) {
			controller.structList.add(createElement())
			controller.refreshClientConnections()
		}
	}

	abstract fun createElement(): T

	companion object {
		fun <T> ensureNonEmpty(
			controllerMapping: BitServerControllerMapping,
			collection: MutableCollection<T>,
			operation: () -> OperationAddElement<T>,
		) {
			if (collection.isEmpty()) {
				collection.add(operation().createElement())
				val controller = controllerMapping.getControllerByTarget(collection) as BitServerStructListController<*>
				controller.refreshClientConnections()
			}
		}
	}
}
