package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.CreatureType
import mardek.editor.client.component.input.BitserCheckbox
import mardek.editor.client.component.sprite.BitserKimSpriteEdit
import mardek.editor.client.component.input.BitserTextField
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.stats.CreatureTypeView

class CreatureTypeOverview(list: BitClientStructList<CreatureType>) : StructListOverview<CreatureType>(list) {

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(300.dp)
		) { BitserKimSpriteEdit(
			it.getSimpleField(null, "icon"), "Creature type icon"
		) })
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(250.dp).padding(horizontal = 10.dp),
		) { BitserTextField(it.getSimpleField(null, "name")) })
		columns.add(Column(
			title = "Encyclopedia people name",
			modifier = Modifier.width(300.dp).padding(horizontal = 10.dp),
		) { BitserTextField(it.getSimpleField(null, "encyclopediaPeopleName")) })
		columns.add(Column(
			title = "Reverts healing",
			modifier = Modifier.width(200.dp).padding(horizontal = 10.dp),
		) { BitserCheckbox(it.getSimpleField(null, "revertsHealing")) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) {
			InlineStructsSaveButton(arrayOf(it))
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(CreatureTypeView.operationAdd) {} }) { Text("Add new") }
		}
	}

	override fun getElementView() = CreatureTypeView.full
}
