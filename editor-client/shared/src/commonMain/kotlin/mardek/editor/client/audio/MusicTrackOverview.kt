package mardek.editor.client.audio

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.audio.MusicTrack
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.audio.BitserMusicButtons
import mardek.editor.client.component.input.BitserDurationField
import mardek.editor.client.component.input.BitserReferenceDropdown
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.audio.MusicCategoryView
import mardek.editor.view.audio.MusicTrackView

class MusicTrackOverview(
	list: BitClientStructList<MusicTrack>,
	private val context: EditorClientContext,
) : StructListOverview<MusicTrack>(list) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(horizontal = 10.dp),
		) { BitserTextField(it.getSimpleField(null, "displayName")) })

		columns.add(Column(
			title = "File name",
			modifier = Modifier.width(200.dp).padding(horizontal = 10.dp),
		) { BitserTextField(it.getSimpleField(null, "fileName")) })

		columns.add(Column(
			title = "Loop after",
			modifier = Modifier.width(120.dp).padding(horizontal = 10.dp),
		) { BitserDurationField(it.getSimpleField(null, "loopAfter")) })

		columns.add(Column(
			title =  "Category",
			modifier = Modifier.width(300.dp).padding(horizontal = 10.dp),
		) { track -> BitserReferenceDropdown(
			track.getStructReferenceField(null, "category"),
			context.audioContent, null, "musicCategories",
			MusicCategoryView.flatList, 250.dp
		) { category -> category.displayName } })

		rightButtons.add(RightButton(modifier = Modifier.width(150.dp)) {
			BitserMusicButtons(it.getSimpleField(null, "fileName"), context.audioPlayer)
		})
		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(MusicTrackView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = MusicTrackView.full
}
