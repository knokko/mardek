package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.stats.StatusEffect
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.sprite.BcSpriteView

object StatusEffectView {

	val flatList: BitStructListConnectionView<StatusEffect>
	val full = BitStructConnectionView(1, BITSER.getProtocol(StatusEffect::class.java))
	val mainList: BitStructListConnectionView<StatusEffect>
	val referenceList: BitReferenceCollectionConnectionView

	val damagePerTurn = BitStructConnectionView(
		1, BITSER.getProtocol(StatusEffect.TurnDamage::class.java)
	)
	val damageWhileWalking = BitStructConnectionView(
		1, BITSER.getProtocol(StatusEffect.WalkDamage::class.java)
	)
	val skipTurn = BitStructConnectionView(
		1, BITSER.getProtocol(StatusEffect.SkipTurn::class.java)
	)

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(StatusEffect::class.java)
	)

	val operationAdd: BitStructListOperation<StatusEffect>
	val operationToggleDamagePerTurn: BitStructOperation
	val operationToggleDamageWhileWalking: BitStructOperation
	val operationToggleSkipTurn: BitStructOperation

	init {
		damagePerTurn.markSimpleField(null, "hpFraction", true, true)
		damagePerTurn.markSimpleField(null, "blinkColor", true, true)
		damagePerTurn.markStructReferenceField(
			null, "element",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		damagePerTurn.markStructReferenceField(
			null, "particleEffect",
			listOf(ParticleView.nameOnlyReference), true, true,
		)
		damagePerTurn.finishRegistration()

		damageWhileWalking.markAllSimpleFields(true, true)
		damageWhileWalking.finishRegistration()

		skipTurn.markSimpleField(null, "chance", true, true)
		skipTurn.markSimpleField(null, "blinkColor", true, true)
		skipTurn.markStructReferenceField(
			null, "particleEffect",
			listOf(ParticleView.nameOnlyReference), true, true,
		)
		skipTurn.finishRegistration()

		val nameOnly = BitFlatStructView(BITSER.getProtocol(StatusEffect::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<StatusEffect>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.markStructFieldAsFlat(null, "icon", true, true)
		full.markStructListField(
			null, "statModifiers",
			listOf(StatModifierView.list), true,
		)
		full.markChildStructField(
			null, "resistances", listOf(ResistancesView.view), true
		)
		full.markChildStructField(
			null, "damagePerTurn",
			listOf(damagePerTurn), false,
		)
		full.markChildStructField(
			null, "damageWhileWalking",
			listOf(damageWhileWalking), false,
		)
		full.markChildStructField(
			null, "skipTurn",
			listOf(skipTurn), false,
		)
		full.markStructReferenceField(
			null, "nullifiesElement",
			listOf(ElementView.nameOnlyReference), true, true
		)
		full.markStructReferenceField(
			null, "elementShell",
			listOf(ElementView.nameOnlyReference), true, true
		)
		full.markStructListField(
			null, "particleEmitters",
			listOf(ParticleEmitterView.list), true,
		)
		operationToggleDamagePerTurn = full.addOperation()
		operationToggleDamageWhileWalking = full.addOperation()
		operationToggleSkipTurn = full.addOperation()
		full.finishRegistration()

		val flatEffectInfo = BitFlatStructView(BITSER.getProtocol(StatusEffect::class.java))
		flatEffectInfo.markStructField(null, "icon", BcSpriteView.fullFlat)
		flatEffectInfo.markSimpleField(null, "abbreviation")
		flatEffectInfo.markSimpleField(null, "name")
		flatEffectInfo.markSimpleField(null, "isPositive")
		flatEffectInfo.finishRegistration()

		mainList = BitStructListConnectionView<StatusEffect>(1, full.protocol, flatEffectInfo)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "name", true, false)
		nameOnlyReference.finishRegistration()

		val referenceFlat = BitFlatStructView(full.protocol)
		referenceFlat.markStructField(null, "icon", BcSpriteView.fullFlat)
		referenceFlat.markSimpleField(null, "name")
		referenceFlat.finishRegistration()

		referenceList = BitReferenceCollectionConnectionView(
			1, referenceFlat, true, true
		)
	}
}
