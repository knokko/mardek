package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerControllerMapping
import mardek.content.ContentWrapper
import mardek.content.inventory.ConsumableDamage
import mardek.content.inventory.ConsumableProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.editor.server.operation.DummySprites
import java.util.UUID

class OperationCreateGrenade : OperationCreateItem("EXPENDABLE") {

	override fun create(
		contentWrapper: ContentWrapper,
		controllerMapping: BitServerControllerMapping,
		itemType: ItemType,
		element: Element,
	) = Item(
		id = UUID.randomUUID(),
		displayName = "New grenade",
		sprite = DummySprites.dummyKimSprite(),
		description = "",
		type = itemType,
		element = element,
		cost = 123,
		equipment = null,
		consumable = ConsumableProperties(
			particleEffect = null,
			blinkColor = 0,
			isFullCure = false,
			restoreHealth = 0,
			restoreMana = 0,
			revive = 0f,
			addStatusEffects = ArrayList(),
			removeStatusEffects = ArrayList(),
			removeNegativeStatusEffects = false,
			statModifiers = ArrayList(),
			damage = ConsumableDamage(power = 1, spirit = 1, element = element),
		),
	)
}
