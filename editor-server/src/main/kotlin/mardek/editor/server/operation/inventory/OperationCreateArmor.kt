package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerControllerMapping
import mardek.content.ContentWrapper
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.content.stats.Resistances
import mardek.editor.server.operation.DummySprites
import java.util.UUID

class OperationCreateArmor : OperationCreateItem("ARMOUR") {

	override fun create(
		contentWrapper: ContentWrapper,
		controllerMapping: BitServerControllerMapping,
		itemType: ItemType,
		element: Element,
	) = Item(
		id = UUID.randomUUID(),
		displayName = "New armor",
		sprite = DummySprites.dummyKimSprite(),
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