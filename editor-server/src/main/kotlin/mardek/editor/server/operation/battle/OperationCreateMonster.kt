package mardek.editor.server.operation.battle

import com.github.knokko.bitser.connection.BitServerContext
import com.github.knokko.bitser.connection.BitServerStructListController
import com.github.knokko.bitser.connection.BitServerStructListOperation
import com.github.knokko.bitser.io.BitInputStream
import mardek.content.ContentWrapper
import mardek.content.animation.AnimationMatrix
import mardek.content.animation.CombatantAnimations
import mardek.content.battle.Monster
import mardek.content.battle.PotentialEquipment
import mardek.content.stats.Resistances
import mardek.editor.server.operation.OperationAddElement
import mardek.editor.server.operation.stats.OperationCreateCreatureType
import mardek.editor.server.operation.stats.OperationCreateElement
import java.util.UUID

class OperationCreateMonster : BitServerStructListOperation<Monster> {

	override fun readRequestData(fromClient: BitInputStream) {}

	override fun execute(
		controller: BitServerStructListController<Monster>, context: BitServerContext
	) {
		val wasQueued = context.globalQueue.offer {
			val root = context.rootStruct as ContentWrapper

			val skeletons = root.content.battle.skeletons
			if (skeletons.isEmpty()) {
				// TODO CHAP2 Make it possible to create skeletons
				println("Failed OperationCreateMonster because there is not a single CombatantSkeleton")
				return@offer
			}

			val elements = root.content.stats.elements
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, elements, ::OperationCreateElement
			)

			val creatureTypes = root.content.stats.creatureTypes
			OperationAddElement.ensureNonEmpty(
				context.controllerMapping, creatureTypes, ::OperationCreateCreatureType
			)

			controller.structList.add(Monster(
				name = "",
				displayName = "",
				animations = CombatantAnimations(skeletons[0], "", AnimationMatrix.DEFAULT),
				className = "",
				type = creatureTypes[0],
				element = elements[0],
				baseStats = ArrayList(0),
				playerStatModifier = 0,
				hpPerLevel = 0,
				attackPerLevelNumerator = 0,
				attackPerLevelDenominator = 0,
				critChance = 0,
				experience = 0,
				loot = ArrayList(),
				plotLoot = ArrayList(),
				dreamLoot = ArrayList(),
				weapon = PotentialEquipment(),
				shield = PotentialEquipment(),
				helmet = PotentialEquipment(),
				armor = PotentialEquipment(),
				accessory1 = PotentialEquipment(),
				accessory2 = PotentialEquipment(),
				resistances = Resistances(),
				elementalShiftResistances = ArrayList(0),
				attackEffects = ArrayList(),
				initialEffects = ArrayList(),
				actions = ArrayList(),
				strategies = ArrayList(),
				meleeCounterAttacks = ArrayList(),
				rangedCounterAttacks = ArrayList(),
				id = UUID.randomUUID(),
				directionalTurnOrderSprite = null,
				objectTurnOrderSprite = null,
				unarmedAttackPower = 0,
			))
			controller.refreshClientConnections()
		}

		if (!wasQueued) println("Failed to queue OperationCreateMonster")
	}
}
