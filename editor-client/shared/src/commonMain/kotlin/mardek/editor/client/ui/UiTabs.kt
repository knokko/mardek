package mardek.editor.client.ui

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview

@Composable
fun UiTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Sprites) SpritesTab(context)
	if (currentTab == NavbarTab.Fonts) FontsTab(context)
}
