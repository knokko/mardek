package mardek.editor.server.operation.particle

import mardek.content.particle.ParticleEffect
import mardek.content.particle.ParticleInheritance
import mardek.editor.server.operation.OperationToggleOptionalStructField
import mardek.editor.view.particle.ParticleView

class OperationToggleParticleInheritance : OperationToggleOptionalStructField<ParticleEffect>(
	ParticleView.inheritance, ParticleEffect::class.java, "inheritance"
) {
	override fun createChildStruct(parentStruct: ParticleEffect) = ParticleInheritance(
		parentStruct, ArrayList(0)
	)
}
