package mardek.editor.server.operation.particle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructController
import com.github.knokko.bitser.connection.BitServerStructOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.BITSER
import mardek.content.particle.LinearParticleSpawnProperties
import mardek.content.particle.ParticleSpawnProperties
import mardek.editor.view.particle.ParticleEmitterView

class OperationMakeParticleEmitterLinear : BitServerStructOperation<ParticleSpawnProperties> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructController<ParticleSpawnProperties>,
		context: BitServerContext,
		connectionHandle: Any,
	) {
		val wasQueued = context.globalQueue.offer {
			if (controller.structInstance.linear != null) return@offer
			context.controllerMapping.remove(controller.structInstance.radial)

			val linearProperties = LinearParticleSpawnProperties()
			SPAWN_PROTOCOL.setFieldValue(controller.structInstance, LINEAR_FIELD_ID, linearProperties)
			SPAWN_PROTOCOL.setFieldValue(controller.structInstance, RADIAL_FIELD_ID, null)
			context.controllerMapping.addIfNotPresent(
				context, listOf(linearProperties),
				listOf(ParticleEmitterView.linearSpawn), null, null,
			)
			controller.refreshClients(HAS_CHANGES_ARRAY)
		}

		if (!wasQueued) println("Warning: failed to queue OperationMakeParticleEmitterLinear")
	}

	companion object {
		val SPAWN_PROTOCOL = BITSER.getProtocol(ParticleSpawnProperties::class.java)!!
		val LINEAR_FIELD_ID = SPAWN_PROTOCOL.getFieldId(null, "linear")
		val RADIAL_FIELD_ID = SPAWN_PROTOCOL.getFieldId(null, "radial")
		val HAS_CHANGES_ARRAY = BooleanArray(SPAWN_PROTOCOL.numFields)

		init {
			HAS_CHANGES_ARRAY[LINEAR_FIELD_ID] = true
			HAS_CHANGES_ARRAY[RADIAL_FIELD_ID] = true
		}
	}
}
