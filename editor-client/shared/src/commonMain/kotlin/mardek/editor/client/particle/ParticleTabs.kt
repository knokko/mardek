package mardek.editor.client.particle

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView

@Composable
fun ParticleTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Particles) FlatStructListOverview.ComposeFromParent(
		context.battleContent, "particles", ParticleView.mainList
	) { ParticleOverview(it, context) }
	if (currentTab == NavbarTab.ParticleSprites) StructListOverview.ComposeFromParent(
		context.battleContent, "particleSprites", ParticleSpriteView.mainList
	) { ParticleSpriteOverview(it, context)  }
}
