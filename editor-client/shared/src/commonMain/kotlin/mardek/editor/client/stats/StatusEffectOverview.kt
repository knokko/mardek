package mardek.editor.client.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStructList
import mardek.content.stats.StatusEffect
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserBoolean
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.stats.StatusEffectView
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import org.jetbrains.compose.resources.painterResource

class StatusEffectOverview(
	list: BitClientStructList<StatusEffect>,
	private val context: EditorClientContext,
) : FlatStructListOverview<StatusEffect>(list) {

	private lateinit var effectControllerToEdit: MutableState<Long?>

	init {
		columns.add(Column(
			title = "Icon",
			modifier = Modifier.width(90.dp)
		) { effect, _ -> ShowBcSprite(
			context.bcSpriteCoder, effect.icon,
			Modifier.size(64.dp).padding(start = 10.dp), "Icon of ${effect.name}",
		) })
		columns.add(Column(
			title = "Abbreviation",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { effect, _ -> BitserText(effect.abbreviation) })

		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(150.dp).padding(start = 10.dp),
		) { effect, _ -> BitserText(effect.name) })
		columns.add(Column(
			title = "Positive?",
			modifier = Modifier.width(100.dp).padding(horizontal = 10.dp),
		) { effect, _ -> BitserBoolean(effect.isPositive) })

		rightButtons.add(RightButton(modifier = Modifier.width(100.dp)) { _, controllerID ->
			Button(onClick = { effectControllerToEdit.value = controllerID }) {
				Icon(painterResource(Res.drawable.edit_24px), contentDescription = null)
			}
		})

		bottomButtons.add {
			Button(onClick = { list.executeOperation(StatusEffectView.operationAdd) {} }) { Text("Add new") }
		}
	}

	@Composable
	override fun initializeState() {
		super.initializeState()
		effectControllerToEdit = remember { mutableStateOf(null) }
	}

	@Composable
	override fun RenderListOrChildScreen(elements: Array<StatusEffect>, controllerIDs: LongArray) {
		val controllerToEdit = this.effectControllerToEdit.value
		if (controllerToEdit == null) {
			super.RenderListOrChildScreen(elements, controllerIDs)
		} else {
			RenderEditScreen(controllerToEdit)
		}
	}

	@Composable
	private fun RenderEditScreen(controllerToEdit: Long) {
		val effect = list.createConnectionToElement(controllerToEdit, StatusEffectView.full)
		EditStatusEffectComponent(effect, context) { effectControllerToEdit.value = null }
	}
}