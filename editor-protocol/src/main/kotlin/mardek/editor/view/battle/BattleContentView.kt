package mardek.editor.view.battle

import com.github.knokko.bitser.connection.BitStructConnectionView
import mardek.content.BITSER
import mardek.content.battle.BattleContent
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView

object BattleContentView {

	val view = BitStructConnectionView(1, BITSER.getProtocol(BattleContent::class.java))

	init {
		view.markStructListField(
			null, "skeletons",
			listOf(CombatantSkeletonView.list), true,
		)
		view.markStructListField(
			null, "monsters",
			listOf(MonsterView.mainList), true,
		)
		view.markStructListField(
			null, "particleSprites",
			listOf(ParticleSpriteView.mainList, ParticleSpriteView.flatList), true,
		)
		view.markStructListField(
			null, "particles",
			listOf(ParticleView.mainList, ParticleView.flatList), true,
		)
		view.finishRegistration()
	}
}
