package mardek.editor.client.inventory

import androidx.compose.runtime.Composable
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView

@Composable
fun ItemsContentTabs(itemsContent: BitClientStruct, statsContent: BitClientStruct, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.ItemTypes) StructListOverview.ComposeFromParent(
		itemsContent, "itemTypes", ItemTypeView.mainList, ::ItemTypeOverview
	)
	if (currentTab == NavbarTab.Items) {
		FlatStructListOverview.ComposeFromParent(itemsContent, "items", ItemView.list) {
			ItemOverview(it, statsContent, itemsContent)
		}
	}
}
