package mardek.editor.client.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitReferenceCollectionConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import kotlinx.coroutines.launch
import mardek.editor.client.component.tracking.ChildReferenceCollection
import mardek.editor.client.component.tracking.ChildStructList
import mardek.editor.client.component.tracking.TrackFlatStructListElements
import mardek.editor.client.component.tracking.TrackReferenceCollectionElements
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

abstract class ReferenceCollectionOverview<T>(
	protected val collection: BitClientReferenceCollection<T>
) {

	protected val columns = mutableListOf<Column<T>>()
	protected val sources = mutableListOf<Source<T>>()
	protected val indirectSources = mutableListOf<IndirectSource<T>>()

	@Composable
	protected open fun initializeState() {}

	protected abstract fun createSourceOptionText(option: T): String

	@Composable
	fun Compose() {
		initializeState()

		val mutateScope = rememberCoroutineScope()
		var controllerIDs by remember { mutableStateOf(LongArray(0)) }
		var elements by remember {
			@Suppress("UNCHECKED_CAST")
			mutableStateOf(emptyArray<Any>() as Array<T>)
		}

		var isLoading by remember { mutableStateOf(true) }

		if (isLoading) {
			Text("Loading...")
		} else {
			RenderList(elements, controllerIDs)
		}

		TrackReferenceCollectionElements(collection) { newElements, newControllerIDs -> mutateScope.launch {
			elements = newElements
			controllerIDs = newControllerIDs
			isLoading = false
		} }
	}

	@Composable
	private fun RenderList(elements: Array<T>, controllerIDs: LongArray) {
		Column {
			Row(modifier = Modifier.padding(bottom = 12.dp).background(Color.LightGray).fillMaxWidth()) {
				for (column in columns) {
					Column(modifier = column.modifier.padding(vertical = 5.dp)) {
						Text(column.title, fontSize = 1.1.em, modifier = Modifier.padding(start = 5.dp))
					}
				}
			}

			for (index in elements.indices) {
				RenderOuterRow(elements[index], controllerIDs[index])
			}

			Row(modifier = Modifier.padding(top = 10.dp).background(Color.LightGray).fillMaxWidth()) {
				Column(modifier = Modifier.align(Alignment.CenterVertically)) {
					Text("Add:", modifier = Modifier.padding(start = 5.dp), fontSize = 1.05.em)
				}
				RenderAddOptionDropdown(controllerIDs)
			}
		}
	}

	@Composable
	private fun RenderAddOptionDropdown(currentControllerIDs: LongArray) {
		val nullableIndirectStructs = indirectSources.map { source -> source.parentStructs() }
		val indirectStructs = nullableIndirectStructs.filterNotNull()
		if (nullableIndirectStructs.size == indirectStructs.size) {
			val combinedSources = sources.toMutableList()
			for (index in indirectStructs.indices) {
				val parentStructs = indirectStructs[index]
				val source = indirectSources[index]
				for (parentStruct in parentStructs) {
					TrackStruct(parentStruct)
					combinedSources.add(Source(parentStruct, source.declaringClass, source.fieldName, source.view))
				}
			}

			RenderAddOptionDropdown(currentControllerIDs, combinedSources)
		}
	}

	@Composable
	private fun RenderAddOptionDropdown(currentControllerIDs: LongArray, combinedSources: List<Source<T>>) {
		val mutateScope = rememberCoroutineScope()
		val nullableOptionsLists = remember {
			combinedSources.map<Source<T>, BitClientStructList<out T>?> { null }.toMutableStateList()
		}

		for ((index, source) in combinedSources.withIndex()) {
			ChildStructList(mutateScope, source.parentStruct, source.declaringClass, source.fieldName, source.view) {
				nullableOptionsLists[index] = it
			}
		}

		val optionsLists = nullableOptionsLists.filterNotNull()
		if (nullableOptionsLists.size == optionsLists.size) {
			RenderAddOptionDropdown(optionsLists, currentControllerIDs)
		}
	}

	@Composable
	private fun RenderAddOptionDropdown(optionsLists: List<BitClientStructList<out T>>, currentControllerIDs: LongArray) {
		val mutateScope = rememberCoroutineScope()

		val nullableOptionsListsElements = remember {
			optionsLists.map<BitClientStructList<out T>, Pair<Array<out T>, LongArray>?> { null }.toMutableStateList()
		}

		for ((index, optionsList) in optionsLists.withIndex()) {
			TrackFlatStructListElements(optionsList) { elements, controllerIDs ->
				mutateScope.launch { nullableOptionsListsElements[index] = Pair(elements, controllerIDs) }
			}
		}

		val optionsListsElements = nullableOptionsListsElements.filterNotNull()
		if (nullableOptionsListsElements.size == optionsListsElements.size) {
			val combinedElements = optionsListsElements.flatMap { it.first.toList() }
			val combinedControllerIDs = optionsListsElements.flatMap { it.second.toList() }
			RenderAddOptionDropdown(combinedElements, combinedControllerIDs, currentControllerIDs)
		}
	}

	@Composable
	@OptIn(ExperimentalMaterial3Api::class)
	private fun RenderAddOptionDropdown(options: List<T>, controllerIDs: List<Long>, currentControllerIDs: LongArray) {
		var expanded by remember { mutableStateOf(false) }
		var filter by remember { mutableStateOf("") }

		ExposedDropdownMenuBox(
			expanded = expanded,
			onExpandedChange = { expanded = it },
			modifier = Modifier.padding(5.dp),
		) {
			OutlinedTextField(
				state = rememberTextFieldState(),
				readOnly = false,
				lineLimits = TextFieldLineLimits.SingleLine,
				contentPadding = PaddingValues(horizontal = 5.dp),
				modifier = Modifier.menuAnchor(
					ExposedDropdownMenuAnchorType.PrimaryEditable, true
				).width(200.dp).height(35.dp),
				textStyle = TextStyle(fontSize = 1.05.em),
				inputTransformation = {
					filter = this.toString()
					expanded = true
				},
			)

			ExposedDropdownMenu(
				expanded = expanded,
				onDismissRequest = { expanded = false }
			) {
				for (index in options.indices) {
					val option = options[index]
					val optionText = createSourceOptionText(option)
					if (!optionText.contains(filter, ignoreCase = true)) continue
					val controllerID = controllerIDs[index]
					if (currentControllerIDs.contains(controllerID)) continue

					DropdownMenuItem(
						text = { Text(optionText) },
						onClick = {
							expanded = false
							collection.addReference(controllerID)
						},
					)
				}
			}
		}
	}

	@Composable
	private fun RenderOuterRow(element: T, controllerID: Long) {
		Row {
			for (column in columns) {
				Column(modifier = column.modifier.align(alignment = Alignment.CenterVertically)) {
					column.content(this, element, controllerID)
				}
			}
			Column(modifier = Modifier.width(100.dp).align(alignment = Alignment.CenterVertically)) {
				IconButton(
					onClick = { collection.removeReference(controllerID) },
					colors = StructListOverview.DELETE_ICON_COLOR,
				) {
					Icon(painterResource(Res.drawable.trash), contentDescription = "Delete element")
				}
			}
		}
	}

	class Column<T>(
		val title: String,
		val modifier: Modifier,
		val content: @Composable ColumnScope.(element: T, controllerID: Long) -> Unit
	)

	class Source<T>(
		val parentStruct: BitClientStruct,
		val declaringClass: Class<*>?,
		val fieldName: String,
		val view: BitStructListConnectionView<out T>
	)

	class IndirectSource<T>(
		val parentStructs: @Composable () -> (List<BitClientStruct>?),
		val declaringClass: Class<*>?,
		val fieldName: String,
		val view: BitStructListConnectionView<out T>
	)

	companion object {

		@Composable
		fun <T> ComposeFromParent(
			parent: BitClientStruct, fieldName: String, view: BitReferenceCollectionConnectionView,
			myConstructor: (BitClientReferenceCollection<T>) -> ReferenceCollectionOverview<T>
		) {
			val mutateScope = rememberCoroutineScope()
			var list by remember { mutableStateOf<BitClientReferenceCollection<T>?>(null)}

			list?.let { myConstructor(it).Compose() }

			ChildReferenceCollection(mutateScope, parent, null, fieldName, view) {
				list = it
			}
		}
	}
}
