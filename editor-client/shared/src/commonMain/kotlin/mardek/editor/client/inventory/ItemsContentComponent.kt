package mardek.editor.client.inventory

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView

@Composable
fun ItemsContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.ItemTypes) StructListOverview.ComposeFromParent(
		context.itemsContent, "itemTypes", ItemTypeView.mainList, ::ItemTypeOverview
	)
	if (currentTab == NavbarTab.Items) {
		FlatStructListOverview.ComposeFromParent(context.itemsContent, "items", ItemView.list) {
			ItemOverview(it, context)
		}
	}
}
