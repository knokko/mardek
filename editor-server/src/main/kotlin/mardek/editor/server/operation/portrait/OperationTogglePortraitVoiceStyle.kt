package mardek.editor.server.operation.portrait

import com.github.knokko.bitser.connection.BitServerContext
import mardek.content.ContentWrapper
import mardek.content.action.DialogueTextStyle
import mardek.content.portrait.PortraitInfo
import mardek.editor.server.operation.GlobalOperationToggleOptionalStructField
import mardek.editor.view.portrait.PortraitInfoView

class OperationTogglePortraitVoiceStyle : GlobalOperationToggleOptionalStructField<PortraitInfo>(
	PortraitInfoView.voiceStyle, PortraitInfo::class.java, "voiceStyle"
) {
	override fun createChildStruct(parentStruct: PortraitInfo, context: BitServerContext) = DialogueTextStyle(
		name = "New voice style",
		font = (context.rootStruct as ContentWrapper).content.fonts.basic2,
		fillColor = -1,
		strokeColor = -1,
		strokeWidth = 1f,
		strokeDistancePower = 1f,
	)
}
