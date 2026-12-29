package mardek.editor.client.portrait

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.portrait.PortraitInfoView

@Composable
fun PortraitContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Portraits) FlatStructListOverview.ComposeFromParent(
		context.portraitsContent, "info", PortraitInfoView.list,
	) { PortraitInfoOverview(it, context) }
}
