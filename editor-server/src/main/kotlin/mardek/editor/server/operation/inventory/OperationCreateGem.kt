package mardek.editor.server.operation.inventory

import com.github.knokko.bitser.connection.BitServerControllerMapping
import com.github.knokko.bitser.connection.BitServerStructListController
import mardek.content.ContentWrapper
import mardek.content.inventory.EquipmentProperties
import mardek.content.inventory.GemProperties
import mardek.content.inventory.Item
import mardek.content.inventory.ItemType
import mardek.content.stats.Element
import mardek.content.stats.Resistances
import mardek.editor.server.operation.DummySprites
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.particle.OperationCreateParticle
import java.util.UUID

class OperationCreateGem : OperationCreateItem("GEMSTONE") {

	override fun create(
		contentWrapper: ContentWrapper,
		controllerMapping: BitServerControllerMapping,
		itemType: ItemType,
		element: Element
	) : Item {
		val particles = contentWrapper.content.battle.particles
		OperationAddElement.ensureNonEmpty(controllerMapping, particles, ::OperationCreateParticle)
		val particle = particles.find { it.name.contains("gems") } ?: particles[0]
		return Item(
			id = UUID.randomUUID(),
			displayName = "New gem",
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
				gem = GemProperties(
					power = 1,
					particleEffect = particle,
					inflictStatusEffects = ArrayList(),
					drainHp = 0f,
				),
				onlyUser = null,
				charismaticPerformanceChance = 0,
			),
			consumable = null,
		)
	}
}
