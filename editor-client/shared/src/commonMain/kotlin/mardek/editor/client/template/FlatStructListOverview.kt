package mardek.editor.client.template

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.github.knokko.bitser.IntegerBitser
import com.github.knokko.bitser.connection.BitClientStructList
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.tracking.ChildStructList
import mardek.editor.client.component.tracking.TrackFlatStructListElements
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.edit_24px
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

abstract class FlatStructListOverview<T>(
	protected val list: BitClientStructList<T>,
	protected val context: EditorClientContext,
) {

	protected val columns = mutableListOf<Column<T>>()
	protected val rightButtons = mutableListOf<RightButton<T>>()
	protected val bottomButtons = mutableListOf<BottomButton>()
	protected val editScreens = mutableListOf<EditScreen>()

	private lateinit var lazyListState: LazyListState

	protected fun addDeleteButton(operation: BitStructListOperation<T>) {
		rightButtons.add(RightButton(Modifier) { _, controllerID ->
			IconButton(
				colors = StructListOverview.DELETE_ICON_COLOR,
				onClick = {
					list.executeOperation(operation) {
						IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
							controllerID, 0, Long.MAX_VALUE, it
						)
					}
				}
			) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete")
			}
		})
	}

	@Composable
	fun Compose() {
		for (editScreen in editScreens) {
			if (editScreen.Init()) {
				rightButtons.add(0, RightButton(Modifier) { _, controllerID ->
					IconButton(
						colors = IconButtonDefaults.filledIconButtonColors(),
						onClick = { editScreen.controllerToEdit.value = controllerID }
					) {
						Icon(painterResource(Res.drawable.edit_24px), contentDescription = "Edit")
					}
				})
			}
		}

		lazyListState = rememberLazyListState()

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
			RenderListOrChildScreen(elements, controllerIDs)
		}

		TrackFlatStructListElements(list) {newElements, newControllerIDs -> mutateScope.launch {
			elements = newElements
			controllerIDs = newControllerIDs
			isLoading = false
		}}
	}

	@Composable
	protected open fun RenderListOrChildScreen(elements: Array<T>, controllerIDs: LongArray) {
		for (screen in editScreens) {
			val controllerToEdit = screen.controllerToEdit.value ?: continue
			val element = list.createConnectionToElement(controllerToEdit, screen.view)
			screen.renderContent(element, context) { screen.controllerToEdit.value = null }
			return
		}
		RenderList(elements, controllerIDs)
	}

	@Composable
	protected open fun RenderList(elements: Array<T>, controllerIDs: LongArray) {
		val scrollState = rememberScrollState()

		Column(modifier = Modifier.fillMaxSize()) {
			Row(modifier = Modifier.fillMaxWidth().background(Color.LightGray)) {
				Row(modifier = Modifier.horizontalScroll(scrollState).padding(bottom = 9.dp, top = 6.dp)) {
					for (column in columns) {
						Column(modifier = column.modifier) {
							Text(column.title, fontSize = 1.1.em, modifier = Modifier.padding(start = 5.dp))
						}
					}
					for (button in rightButtons) {
						Column(modifier = button.modifier) {}
					}
				}
			}

			Box(Modifier.weight(1f)) {
				LazyColumn(modifier = Modifier.fillMaxHeight(), state = lazyListState) {
					itemsIndexed(elements, key = { index, _ -> controllerIDs[index] }) { index, element ->
						val controllerID = controllerIDs[index]
						RenderOuterRow(element, controllerID, scrollState)
					}
				}
			}

			if (bottomButtons.isNotEmpty()) {
				Row(modifier = Modifier.background(Color.LightGray).fillMaxWidth()) {
					for (button in bottomButtons) button(this)
				}
			}
		}
	}

	@Composable
	private fun RenderOuterRow(element: T, controllerID: Long, scrollState: ScrollState) {
		Row(modifier = Modifier.horizontalScroll(scrollState)) {
			RenderInnerRow(element, controllerID)
		}
	}

	@Composable
	protected fun RenderInnerRow(element: T, controllerID: Long) {
		Row {
			for (column in columns) {
				Column(modifier = column.modifier.align(alignment = Alignment.CenterVertically)) {
					column.content(this, element, controllerID)
				}
			}
			for (button in rightButtons) {
				Column(modifier = button.modifier.align(alignment = Alignment.CenterVertically)) {
					button.content(this, element, controllerID)
				}
			}
		}
	}

	class Column<T>(
		val title: String,
		val modifier: Modifier,
		val content: @Composable ColumnScope.(element: T, controllerID: Long) -> Unit
	)

	class RightButton<T>(
		val modifier: Modifier,
		val content: @Composable ColumnScope.(element: T, controllerID: Long) -> Unit
	)

	class EditScreen(
		val view: BitStructConnectionView,
		val renderContent: @Composable (BitClientStruct, EditorClientContext, goBack: () -> Unit) -> Unit,
	) {
		lateinit var controllerToEdit: MutableState<Long?>

		@Composable
		fun Init(): Boolean {
			if (this::controllerToEdit.isInitialized) return false
			controllerToEdit = remember { mutableStateOf(null) }
			return true
		}
	}

	typealias BottomButton = @Composable RowScope.() -> Unit

	companion object {

		@Composable
		fun <T> ComposeFromParent(
			parent: BitClientStruct, fieldName: String, view: BitStructListConnectionView<T>,
			myConstructor: (BitClientStructList<T>) -> FlatStructListOverview<T>
		) {
			val mutateScope = rememberCoroutineScope()
			var list by remember { mutableStateOf<BitClientStructList<T>?>(null)}

			list?.let { myConstructor(it).Compose() }

			ChildStructList(mutateScope, parent, null, fieldName, view) {
				list = it
			}
		}
	}
}
