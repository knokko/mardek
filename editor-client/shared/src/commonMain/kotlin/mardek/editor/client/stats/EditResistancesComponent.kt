package mardek.editor.client.stats

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.view.stats.EffectResistanceView
import mardek.editor.view.stats.ElementalResistanceView
import mardek.editor.view.stats.ResistancesView

@Composable
fun EditResistancesComponent(parent: BitClientStruct, fieldName: String, context: EditorClientContext) {
	val mutateScope = rememberCoroutineScope()
	var resistances by remember { mutableStateOf<BitClientStruct?>(null) }

	resistances?.let { finalResistances ->
		EditComponents.InlineStructList(
			finalResistances, "elements", "Elemental resistances",
			450.dp, ElementalResistanceView.list,
		) { ElementalResistanceList(it, context) }
		EditComponents.InlineStructList(
			finalResistances, "effects", "Status effect resistances",
			500.dp, EffectResistanceView.list,
		) { EffectResistanceList(it, context) }
	}

	ChildStruct(mutateScope, parent, null, fieldName, ResistancesView.view) {
		resistances = it
	}
}
