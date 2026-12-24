package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerControllerMapping
import mardek.content.ContentWrapper
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.Item
import mardek.content.inventory.WeaponProperties
import mardek.content.stats.Resistances
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites
import java.util.UUID

class OperationCreateWeapon : OperationCreateItem("WEAPON") {

	override fun create(
		contentWrapper: ContentWrapper,
		controllerMapping: BitServerControllerMapping,
		itemType: ItemType,
		element: Element,
	) = Item(
		id = UUID.randomUUID(),
		displayName = "New weapon",
		sprite = DummySprites.dummyKimSprite(),
		description = "",
		type = itemType,
		element = element,
		cost = 123,
		equipment = EquipmentProperties(
			skills = ArrayList(0),
			stats = ArrayList(0),
			elementalBonuses = ArrayList(0),
			resistances = Resistances(),
			autoEffects = ArrayList(0),
			weapon = WeaponProperties(
				hitChance = 100,
				critChance = 10,
				hpDrain = 0f,
				mpDrain = 0f,
				effectiveAgainstCreatureTypes = ArrayList(0),
				effectiveAgainstElements = ArrayList(0),
				addEffects = ArrayList(0),
				hitSound = null,
			),
			gem = null,
			onlyUser = null,
			charismaticPerformanceChance = 0,
		),
		consumable = null,
	)
}
