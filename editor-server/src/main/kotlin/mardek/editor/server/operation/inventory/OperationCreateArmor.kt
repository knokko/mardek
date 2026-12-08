package mardek.editor.server.operation.inventory

import mardek.content.ContentWrapper
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.sprite.KimSprite
import mardek.content.stats.Element
import mardek.content.stats.Resistances
import java.util.UUID

class OperationCreateArmor : OperationCreateItem("ARMOUR") {

	override fun create(contentWrapper: ContentWrapper, sprite: KimSprite, itemType: ItemType, element: Element) = Item(
		id = UUID.randomUUID(),
		displayName = "New armor",
		sprite = sprite,
		description = "",
		type = itemType,
		element = element,
		cost = 123,
		equipment = EquipmentProperties(
			skills = ArrayList(),
			stats = ArrayList(),
			elementalBonuses = ArrayList(),
			resistances = Resistances(),
			autoEffects = ArrayList(),
			weapon = null,
			gem = null,
			onlyUser = null,
			charismaticPerformanceChance = 0,
		),
		consumable = null,
	)
}