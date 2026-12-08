package mardek.editor.client.stats

import androidx.compose.runtime.Composable
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.stats.CreatureTypeView

@Composable
fun StatsContentTabs(statsContent: BitClientStruct, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.CreatureTypes) StructListOverview.ComposeFromParent(
		statsContent, "creatureTypes", CreatureTypeView.mainList, ::CreatureTypeOverview
	)
}
