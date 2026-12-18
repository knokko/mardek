package mardek.editor.client.audio

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.audio.MusicCategory
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.sprite.BitserBcSpriteEdit
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.audio.MusicCategoryView

class MusicCategoryOverview(
	list: BitClientStructList<MusicCategory>,
	private val context: EditorClientContext
) : StructListOverview<MusicCategory>(list) {

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(350.dp)
		) { BitserBcSpriteEdit(
			it.getSimpleField(null, "icon"), "Music category icon",
			70.dp, context.bcSpriteCoder,
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp),
		) { BitserTextField(it.getSimpleField(null, "displayName")) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(MusicCategoryView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = MusicCategoryView.full
}
