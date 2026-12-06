package mardek.editor.view

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.inventory.WeaponProperties
import mardek.content.sprite.KimSprite
import mardek.content.stats.Element

object ItemView {

	val fullItem = BitStructConnectionView(1, BITSER.getProtocol(Item::class.java))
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
		fullItem.markStructFieldAsFlat(null, "sprite", true, true)
		fullItem.markStructReferenceField(
			null, "type",
			listOf(ItemTypeView.nameOnlyReference), true, true
		)
		fullItem.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true
		)
		fullItem.markChildStructField(
			null, "equipment", listOf(equipment), true
		)
		fullItem.finishRegistration()

		val flatSpriteInfo = BitFlatStructView(BITSER.getProtocol(KimSprite::class.java))
		flatSpriteInfo.markSimpleField(null, "data")
		flatSpriteInfo.markSimpleField(null, "version")
		flatSpriteInfo.markSimpleField(null, "header")
		flatSpriteInfo.finishRegistration()

		val flatTypeInfo = BitFlatStructView(BITSER.getProtocol(ItemType::class.java))
		flatTypeInfo.markSimpleField(null, "displayName")
		flatTypeInfo.finishRegistration()

		val flatElementInfo = BitFlatStructView(BITSER.getProtocol(Element::class.java))
		flatElementInfo.markSimpleField(null, "properName")
		flatElementInfo.finishRegistration()

		val flatItemInfo = BitFlatStructView(fullItem.protocol)
		flatItemInfo.markStructField(null, "sprite", flatSpriteInfo)
		flatItemInfo.markSimpleField(null, "displayName")
		flatItemInfo.markStructField(null, "type", flatTypeInfo)
		flatItemInfo.markStructField(null, "element", flatElementInfo)
		flatItemInfo.markSimpleField(null, "cost")
		flatItemInfo.finishRegistration()

		list = BitStructListConnectionView<Item>(1, fullItem.protocol, flatItemInfo)
		list.addElementsView(fullItem)
		operationAddWeapon = list.addOperation()
		list.finishRegistration()
	}
}
