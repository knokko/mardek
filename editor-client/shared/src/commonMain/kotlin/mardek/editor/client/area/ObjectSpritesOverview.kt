package mardek.editor.client.area

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.sprite.ObjectSprites
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.sprite.BitserKimSpriteArrayEdit
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.area.ObjectSpritesView

class ObjectSpritesOverview(
	list: BitClientStructList<ObjectSprites>
) : StructListOverview<ObjectSprites>(list) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp),
		) { BitserTextField(it.getSimpleField(null, "flashName")) })
		columns.add(Column(
			title = "Frames",
			modifier = Modifier.width(1300.dp)
		) { BitserKimSpriteArrayEdit(
			it.getSimpleField(null, "frames"),
			1, "Frames to edit",
		) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(ObjectSpritesView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = ObjectSpritesView.full
}
