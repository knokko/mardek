package mardek.editor.client.stats

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatusEffectView

@Composable
fun StatsContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Elements) FlatStructListOverview.ComposeFromParent(
		context.statsContent, "elements", ElementView.mainList
	) { ElementOverview(it, context) }
	if (currentTab == NavbarTab.StatusEffects) FlatStructListOverview.ComposeFromParent(
		context.statsContent, "statusEffects", StatusEffectView.mainList
	) { StatusEffectOverview(it, context) }
	if (currentTab == NavbarTab.CreatureTypes) StructListOverview.ComposeFromParent(
		context.statsContent, "creatureTypes", CreatureTypeView.mainList, ::CreatureTypeOverview
	)
}
