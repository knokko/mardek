package mardek.editor.client.area

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.sprite.DirectionalSprites
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.sprite.BitserKimSpriteArrayEdit
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.area.DirectionalSpritesView

class DirectionalSpritesOverview(
	list: BitClientStructList<DirectionalSprites>
) : StructListOverview<DirectionalSprites>(list) {

	init {
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp),
		) { BitserTextField(it.getSimpleField(null, "name")) })
		columns.add(Column(
			title = "Sprites",
			modifier = Modifier.width(1400.dp)
		) { BitserKimSpriteArrayEdit(
			it.getSimpleField(null, "sprites"),
			4, "Sprites to edit",
		) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(DirectionalSpritesView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = DirectionalSpritesView.full
}
