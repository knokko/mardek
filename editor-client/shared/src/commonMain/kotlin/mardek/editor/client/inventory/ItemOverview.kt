package mardek.editor.client.inventory

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.content.inventory.Item
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowKimSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.inventory.ItemView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class ItemOverview(
	list: BitClientStructList<Item>,
	private val statsContent: BitClientStruct,
	private val itemsContent: BitClientStruct,
) : FlatStructListOverview<Item>(list) {

	private lateinit var itemControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Sprite",
			modifier = Modifier.width(90.dp)
		) { item, _ -> ShowKimSprite(item.sprite, Modifier.size(64.dp).padding(start = 10.dp)) })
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

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { itemControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = null)
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ItemView.operationAddSimpleItem) {} }) { Text("Add simple item") }
			Button(onClick = { list.executeOperation(ItemView.operationAddWeapon) {} }) { Text("Add weapon") }
			Button(onClick = { list.executeOperation(ItemView.operationAddArmor) {} }) { Text("Add armor") }
			Button(onClick = { list.executeOperation(ItemView.operationAddGem) {} }) { Text("Add gem") }
			Button(onClick = { list.executeOperation(ItemView.operationAddPotion) {} }) { Text("Add potion") }
			Button(onClick = { list.executeOperation(ItemView.operationAddGrenade) {} }) { Text("Add grenade") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		itemControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<Item>, controllerIDs: LongArray) {
		val controllerToEdit = this.itemControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val item = list.createConnectionToElement(controllerToEdit, ItemView.fullItem)
		EditItemComponent(item, itemsContent, statsContent) { itemControllerToEdit.value = null }
	}
}
