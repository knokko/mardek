package mardek.editor.client.audio

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.audio.SoundEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.audio.BitserSoundEdit
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.audio.SoundEffectView

class SoundEffectOverview(
	list: BitClientStructList<SoundEffect>,
	private val context: EditorClientContext
) : StructListOverview<SoundEffect>(list) {

	init {
		columns.add(Column(
			title = "Sound",
			modifier = Modifier.width(350.dp)
		) {
			BitserSoundEdit(it.getSimpleField(null, "oggData"), context.audioPlayer)
		})
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp),
		) { BitserTextField(it.getSimpleField(null, "flashName")) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(SoundEffectView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = SoundEffectView.full
}
