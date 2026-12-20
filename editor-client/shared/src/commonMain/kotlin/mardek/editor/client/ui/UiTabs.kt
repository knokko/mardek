package mardek.editor.client.ui

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab

@Composable
fun UiTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.UiSprites) SpritesTab(context)
	if (currentTab == NavbarTab.Fonts) FontsTab(context)
}
