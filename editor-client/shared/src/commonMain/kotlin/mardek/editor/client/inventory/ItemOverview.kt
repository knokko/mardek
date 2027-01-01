package mardek.editor.client.inventory

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.inventory.Item
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.inventory.ItemView

class ItemOverview(
	list: BitClientStructList<Item>,
	context: EditorClientContext,
) : FlatStructListOverview<Item>(list, context) {

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(90.dp)
		) { item, _ -> ShowKimSprite(
			item.sprite, Modifier.size(64.dp).padding(start = 10.dp), "Sprite of ${item.displayName}"
		) })
		columns.add(Column(
			title = "Display name",
			modifier = Modifier.width(250.dp).padding(start = 10.dp),
		) { item, _ -> BitserText(item.displayName) })
		columns.add(Column(
			title = "Item type",
			modifier = Modifier.width(250.dp),
		) { item, _ -> BitserText(item.type.displayName) })
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(100.dp),
		) { item, _ -> BitserText(item.element?.properName ?: "") })
		columns.add(Column(
			title = "Cost",
			modifier = Modifier.width(100.dp),
		) { item, _ -> BitserText(item.cost.toString()) })

		editScreens.add(EditScreen(ItemView.fullItem, ::EditItemComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddSimpleItem) {} }) { Text("Add simple item") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddWeapon) {} }) { Text("Add weapon") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddArmor) {} }) { Text("Add armor") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddGem) {} }) { Text("Add gem") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddPotion) {} }) { Text("Add potion") }
		}
		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddGrenade) {} }) { Text("Add grenade") }
		}
	}
}
