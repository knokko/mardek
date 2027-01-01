package mardek.editor.client.portrait

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.portrait.PortraitInfo
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.portrait.PortraitInfoView

class PortraitInfoOverview(
	list: BitClientStructList<PortraitInfo>,
	context: EditorClientContext,
) : FlatStructListOverview<PortraitInfo>(list, context) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 10.dp),
		) { info, _ -> BitserText(info.flashName) })

		editScreens.add(EditScreen(PortraitInfoView.full, ::EditPortraitInfoComponent))

		bottomButtons.add {
			Button(onClick = { list.executeOperation(PortraitInfoView.operationAdd) {} }) { Text("Add portrait") }
		}
	}
}
