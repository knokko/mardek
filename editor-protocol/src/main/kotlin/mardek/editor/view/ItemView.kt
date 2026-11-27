package mardek.editor.view

import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.WeaponProperties

object ItemView {

	val item = BitStructConnectionView(1, BITSER.getProtocol(Item::class.java))
	val weapon = BitStructConnectionView(
		1, BITSER.getProtocol(WeaponProperties::class.java)
	)
	val equipment = BitStructConnectionView(
		1, BITSER.getProtocol(EquipmentProperties::class.java)
	)
	val list: BitStructListConnectionView<Item>

	val operationAddWeapon: BitStructListOperation<Item>

	init {
		item.markAllSimpleFields(true, true)
		item.markStructReferenceField(
			null, "type",
			listOf(ItemTypeView.nameOnlyReference), true, true
		)
		item.markChildStructField(
			null, "equipment", listOf(equipment), true
		)
		item.finishRegistration()

		weapon.markAllSimpleFields(true, true)
		weapon.finishRegistration()

		equipment.markAllSimpleFields(true, true)
		equipment.markChildStructField(
			null, "weapon", listOf(weapon), true
		)
		equipment.finishRegistration()

		list = BitStructListConnectionView<Item>(1, item.protocol)
		list.addElementsView(item)
		operationAddWeapon = list.addOperation()
		list.finishRegistration()
	}
}