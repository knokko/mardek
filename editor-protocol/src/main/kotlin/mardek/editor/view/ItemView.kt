package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.WeaponProperties

object ItemView {

	val fullItem = BitStructConnectionView(1, BITSER.getProtocol(Item::class.java))
	val itemInfo = BitStructConnectionView(2, fullItem.protocol)
	val weapon = BitStructConnectionView(
		1, BITSER.getProtocol(WeaponProperties::class.java)
	)
	val equipment = BitStructConnectionView(
		1, BITSER.getProtocol(EquipmentProperties::class.java)
	)
	val list: BitStructListConnectionView<Item>

	val operationAddWeapon: BitStructListOperation<Item>

	init {
		weapon.markAllSimpleFields(true, true)
		weapon.finishRegistration()

		equipment.markAllSimpleFields(true, true)
		equipment.markChildStructField(
			null, "weapon", listOf(weapon), true
		)
		equipment.finishRegistration()

		fullItem.markAllSimpleFields(true, true)
		fullItem.markStructReferenceField(
			null, "type",
			listOf(ItemTypeView.nameOnlyReference), true, true
		)
		fullItem.markChildStructField(
			null, "equipment", listOf(equipment), true
		)
		fullItem.finishRegistration()

		itemInfo.markSimpleField(null, "displayName", true, false)
		itemInfo.markStructReferenceField(
			null, "type",
			listOf(ItemTypeView.nameOnlyReference), true, false,
		)
		itemInfo.markSimpleField(null, "cost", true, false)
		itemInfo.finishRegistration()

		list = BitStructListConnectionView<Item>(1, fullItem.protocol)
		list.addElementsView(fullItem)
		list.addElementsView(itemInfo)
		operationAddWeapon = list.addOperation()
		list.finishRegistration()
	}
}