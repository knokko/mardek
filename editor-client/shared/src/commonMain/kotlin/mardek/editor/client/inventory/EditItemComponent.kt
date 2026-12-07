package mardek.editor.client.inventory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.CoroutineScope
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.ElementView
import mardek.editor.view.ItemTypeView
import mardek.editor.view.ItemView

@Composable
fun EditItemComponent(
	item: BitClientStruct,
	itemsContent: BitClientStruct,
	statsContent: BitClientStruct,
	goBack: () -> Unit,
) {
	val mutateScope = rememberCoroutineScope()
	val scrollState = rememberScrollState()
	var equipment by remember { mutableStateOf<BitClientStruct?>(null) }
	var weapon by remember { mutableStateOf<BitClientStruct?>(null) }

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("General properties")
				EditComponents.KimSpriteRow(item, "sprite", "Sprite")
				EditComponents.TextFieldRow(item, "displayName", "Display name", 200.dp)
				EditComponents.TextAreaRows(item, "description", "Description", 900.dp, 100.dp)
				EditComponents.IntFieldRow(item, "cost", "Cost (price)", 100.dp, "gold")
				EditComponents.ReferenceDropdownRow(
					item, "type", "Type", 200.dp,
					itemsContent, "itemTypes", ItemTypeView.flatList,
				) { it.displayName }
				EditComponents.ReferenceDropdownRow(
					item, "element", "Element", 100.dp,
					statsContent, "elements", ElementView.flatList,
				) { it.properName }
				equipment?.let { EquipmentPropertiesComponent(it, mutateScope) { newWeapon -> weapon = newWeapon } }
				weapon?.let { WeaponPropertiesComponent(it) }
			}
		}

		// TODO BITSER Consumable
		Row { DedicatedStructsSaveButtons(arrayOf(item, equipment, weapon), goBack) }
	}

	TrackStruct(item)
	ChildStruct(mutateScope, item, null, "equipment", ItemView.equipment) { equipment = it }
}

@Composable
fun EquipmentPropertiesComponent(equipment: BitClientStruct, mutateScope: CoroutineScope, setWeapon: (BitClientStruct?) -> Unit) {
	EditComponents.HeaderRow("Equipment properties")

	EditComponents.IntFieldRow(
		equipment,
		"charismaticPerformanceChance",
		"Charismatic performance chance",
		50.dp,
		"%"
	)

	ChildStruct(mutateScope, equipment, null, "weapon", ItemView.weapon, setWeapon)
}

@Composable
fun WeaponPropertiesComponent(weapon: BitClientStruct) {
	EditComponents.HeaderRow("Weapon properties")
	EditComponents.IntFieldRow(weapon, "hitChance", "Hit chance", 50.dp, "%")
	EditComponents.IntFieldRow(weapon, "critChance", "Critical hit chance", 50.dp, "%")
	EditComponents.FloatFieldRow(weapon, "hpDrain", "HP Drain", 50.dp, "(between 0.0 and 1.0)")
	EditComponents.FloatFieldRow(weapon, "mpDrain", "MP Drain", 50.dp, "(between 0.0 and 1.0)")
}
