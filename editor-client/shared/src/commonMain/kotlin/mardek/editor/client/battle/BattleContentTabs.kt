package mardek.editor.client.battle

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.battle.MonsterView

@Composable
fun BattleContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Monsters) FlatStructListOverview.ComposeFromParent(
		context.battleContent, "monsters", MonsterView.mainList
	) { MonsterOverview(it, context) }
}
