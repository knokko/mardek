package mardek.editor.server.operation.particle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructController
import com.github.knokko.bitser.connection.BitServerStructOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.particle.ParticleSpawnProperties
import mardek.content.particle.RadialParticleSpawnProperties
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear.Companion.HAS_CHANGES_ARRAY
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear.Companion.LINEAR_FIELD_ID
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear.Companion.RADIAL_FIELD_ID
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear.Companion.SPAWN_PROTOCOL
import mardek.editor.view.particle.ParticleEmitterView

class OperationMakeParticleEmitterRadial: BitServerStructOperation<ParticleSpawnProperties> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructController<ParticleSpawnProperties>,
		context: BitServerContext,
		connectionHandle: Any,
	) {
		val wasQueued = context.globalQueue.offer {
			if (controller.structInstance.radial != null) return@offer
			context.controllerMapping.remove(controller.structInstance.linear)

			val radialProperties = RadialParticleSpawnProperties(
				minRadius = 0f,
				shiftMinRadius = 0f,
				maxRadius = 0f,
				shiftMaxRadius = 0f,
				evenlySpaced = null,
				shiftEvenlySpaced = 0f,
				rotateToMoveDirection = false,
				minVelocity = 0f,
				maxVelocity = 0f,
			)
			SPAWN_PROTOCOL.setFieldValue(controller.structInstance, LINEAR_FIELD_ID, null)
			SPAWN_PROTOCOL.setFieldValue(controller.structInstance, RADIAL_FIELD_ID, radialProperties)
			context.controllerMapping.addIfNotPresent(
				context, listOf(radialProperties),
				listOf(ParticleEmitterView.radialSpawn), null, null,
			)
			controller.refreshClients(HAS_CHANGES_ARRAY)
		}

		if (!wasQueued) println("Warning: failed to queue OperationMakeParticleEmitterLinear")
	}
}
