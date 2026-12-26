package mardek.editor.server.operation

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructController
import com.github.knokko.bitser.connection.BitServerStructOperation
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.BITSER

abstract class GlobalOperationToggleOptionalStructField<T>(
	private val childView: BitStructConnectionView,
	parentClass: Class<T>,
	fieldName: String
) : BitServerStructOperation<T> {

	private val parentProtocol = BITSER.getProtocol(parentClass)
	private val fieldID = parentProtocol.getFieldId(null, fieldName)
	private val hasChangesArray = BooleanArray(parentProtocol.numFields)

	init {
		hasChangesArray[fieldID] = true
	}

	protected abstract fun createChildStruct(parentStruct: T, context: BitServerContext): Any

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructController<T>,
		context: BitServerContext,
		connectionHandle: Any
	) {
		val didQueue = context.globalQueue.offer {
			val oldChild = parentProtocol.getFieldValue(controller.structInstance, fieldID)
			if (oldChild == null) {
				val newChild = createChildStruct(controller.structInstance, context)
				parentProtocol.setFieldValue(
					controller.structInstance, fieldID, newChild
				)
				context.controllerMapping.addIfNotPresent(
					context, listOf(newChild),
					listOf(childView), null, null,
				)
			} else {
				context.controllerMapping.remove(oldChild)
				parentProtocol.setFieldValue(
					controller.structInstance, fieldID, null
				)
			}

			controller.refreshClients(hasChangesArray)
		}

		if (!didQueue) println("Failed to enqueue ${this.javaClass.simpleName}")
	}
}
