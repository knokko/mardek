package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.battle.BattleContent
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView

object BattleContentView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(BattleContent::class.java))

	init {
		view.markStructListField(null, "particleSprites", ParticleSpriteView.mainList, true)
		view.markStructListField(null, "particleSprites", ParticleSpriteView.flatList, true)
		view.markStructListField(null, "particles", ParticleView.mainList, true)
		view.markStructListField(null, "particles", ParticleView.flatList, true)
		view.finishRegistration()
	}
}
