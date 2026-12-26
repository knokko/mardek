package mardek.editor.view.stats

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.sprite.BcSprite
import mardek.content.stats.StatusEffect
import mardek.editor.view.particle.ParticleEmitterView

object StatusEffectView {

	val flatList: BitStructListConnectionView<StatusEffect>
	val full = BitStructConnectionView(1, BITSER.getProtocol(StatusEffect::class.java))
	val mainList: BitStructListConnectionView<StatusEffect>
	val referenceList: BitReferenceCollectionConnectionView

	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(StatusEffect::class.java)
	)

	val operationAdd: BitStructListOperation<StatusEffect>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(StatusEffect::class.java))
		nameOnly.markSimpleField(null, "name")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView<StatusEffect>(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markAllSimpleFields(true, true)
		for (structField in arrayOf("damageWhileWalking", "icon")) {
			full.markStructFieldAsFlat(null, structField, true, true)
		}
		full.markStructListField(
			null, "statModifiers",
			listOf(StatModifierView.list), true,
		)
		full.markChildStructField(
			null, "resistances", listOf(ResistancesView.view), true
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
		full.finishRegistration()

		val flatSpriteView = BitFlatStructView(BITSER.getProtocol(BcSprite::class.java))
		flatSpriteView.markAllSimpleFields()
		flatSpriteView.finishRegistration()

		val flatEffectInfo = BitFlatStructView(BITSER.getProtocol(StatusEffect::class.java))
		flatEffectInfo.markStructField(null, "icon", flatSpriteView)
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

		val flatIcon = BitFlatStructView(BITSER.getProtocol(BcSprite::class.java))
		flatIcon.markAllSimpleFields()
		flatIcon.finishRegistration()

		val referenceFlat = BitFlatStructView(full.protocol)
		referenceFlat.markStructField(null, "icon", flatIcon)
		referenceFlat.markSimpleField(null, "name")
		referenceFlat.finishRegistration()

		referenceList = BitReferenceCollectionConnectionView(
			1, referenceFlat, true, true
		)
	}
}
