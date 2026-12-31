package mardek.editor.client.area

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.area.DirectionalSpritesView
import mardek.editor.view.area.ObjectSpritesView

@Composable
fun AreaContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.DirectionalSprites) StructListOverview.ComposeFromParent(
		context.areaContent, "characterSprites",
		DirectionalSpritesView.mainList, ::DirectionalSpritesOverview,
	)
	if (currentTab == NavbarTab.ObjectSprites) StructListOverview.ComposeFromParent(
		context.areaContent, "objectSprites",
		ObjectSpritesView.mainList, ::ObjectSpritesOverview
	)
}
