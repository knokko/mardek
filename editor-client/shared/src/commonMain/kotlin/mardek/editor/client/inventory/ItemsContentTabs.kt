package mardek.editor.client.inventory

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView
import mardek.editor.view.inventory.PlotItemView

@Composable
fun ItemsContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.Items) FlatStructListOverview.ComposeFromParent(
		context.itemsContent, "items", ItemView.mainList
	) { ItemOverview(it, context) }
	if (currentTab == NavbarTab.PlotItems) FlatStructListOverview.ComposeFromParent(
		context.itemsContent, "plotItems", PlotItemView.mainList
	) { PlotItemOverview(it, context) }
	if (currentTab == NavbarTab.ItemTypes) StructListOverview.ComposeFromParent(
		context.itemsContent, "itemTypes", ItemTypeView.mainList, ::ItemTypeOverview
	)
}
