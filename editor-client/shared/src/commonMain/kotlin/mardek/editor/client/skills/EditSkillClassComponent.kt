package mardek.editor.client.skills

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.view.skills.ActiveSkillView

@Composable
fun EditSkillClassComponent(skillClass: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()

	Column(modifier = Modifier.fillMaxHeight()) {
		Box(modifier = Modifier.weight(1f)) {
			Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
				EditComponents.HeaderRow("Edit skill class")
				EditComponents.TextFieldRow(skillClass, "name", "Name", 150.dp)
				EditComponents.TextAreaRows(
					skillClass, "description",
					"Description", 900.dp, 100.dp,
				)
				EditComponents.KimSpriteRow(skillClass, "icon", "Icon")
				EditComponents.InlineFlatStructList(
					skillClass, "actions", "Actions",
					400.dp, ActiveSkillView.mainList,
				) { ActiveSkillList(it, context) }
			}
		}

		Row { DedicatedStructsSaveButtons(arrayOf(skillClass), goBack) }
	}

	TrackStruct(skillClass)
}
