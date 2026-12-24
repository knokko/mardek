package mardek.editor.server.operation.particle

import mardek.content.particle.ParticleSprite
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement

class OperationCreateParticleSprite : OperationAddElement<ParticleSprite>() {

	override fun createElement() = ParticleSprite("New particle sprite", DummySprites.dummyBcSprite())
}
