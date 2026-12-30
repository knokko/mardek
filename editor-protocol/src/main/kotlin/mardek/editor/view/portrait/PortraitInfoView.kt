package mardek.editor.view.portrait

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import com.github.knokko.bitser.connection.BitStructOperation
import mardek.content.BITSER
import mardek.content.action.DialogueTextStyle
import mardek.content.portrait.PortraitInfo
import mardek.editor.view.stats.ElementView
import mardek.editor.view.ui.FontsView

object PortraitInfoView {

	val full = BitStructConnectionView(1, BITSER.getProtocol(PortraitInfo::class.java))
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(PortraitInfo::class.java)
	)
	val list: BitStructListConnectionView<PortraitInfo>

	val operationAdd: BitStructListOperation<PortraitInfo>
	val operationToggleVoiceStyle: BitStructOperation

	val voiceStyle = BitStructConnectionView(
		1, BITSER.getProtocol(DialogueTextStyle::class.java)
	)

	init {
		voiceStyle.markAllSimpleFields(true, true)
		voiceStyle.markStructReferenceField(
			null, "font",
			listOf(FontsView.emptyFont), true, true,
		)
		voiceStyle.finishRegistration()

		full.markAllSimpleFields(true, true)
		full.markChildStructField(
			null, "voiceStyle",
			listOf(voiceStyle), false,
		)
		full.markStructReferenceField(
			null, "elementalBackground",
			listOf(ElementView.nameOnlyReference), true, true,
		)
		operationToggleVoiceStyle = full.addOperation()
		full.finishRegistration()

		nameOnlyReference.markSimpleField(null, "flashName", true, false)
		nameOnlyReference.finishRegistration()

		val flatName = BitFlatStructView(BITSER.getProtocol(PortraitInfo::class.java))
		flatName.markSimpleField(null, "flashName")
		flatName.finishRegistration()

		list = BitStructListConnectionView(1, flatName)
		operationAdd = list.addOperation()
		list.addElementsView(full)
		list.finishRegistration()
	}
}
