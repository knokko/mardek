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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import mardek.editor.client.component.tracking.ChildStructList
import mardek.editor.client.component.tracking.InlineStructsSaveButton
import mardek.editor.client.component.tracking.TrackNestedStructListElements
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor_client.shared.generated.resources.Res
import mardek.editor_client.shared.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

abstract class StructListOverview<T>(
	protected val list: BitClientStructList<T>
) {

	protected val columns = mutableListOf<Column>()
	protected val rightButtons = mutableListOf<RightButton>()
	protected val bottomButtons = mutableListOf<BottomButton>()
	private lateinit var lazyListState: LazyListState

	protected fun addDeleteButton(operation: BitStructListOperation<T>) {
		rightButtons.add(RightButton(Modifier) { element ->
			IconButton(
				colors = DELETE_ICON_COLOR,
				onClick = {
					list.executeOperation(operation) {
						IntegerBitser.encodeVariableIntegerUsingTerminatorBits(
							element.controllerID, 0, Long.MAX_VALUE, it
						)
					}
				}
			) {
				Icon(painterResource(Res.drawable.trash), contentDescription = "Delete")
			}
		})
	}

	protected fun addSaveButton() {
		rightButtons.add(RightButton(Modifier) { element ->
			InlineStructsSaveButton(arrayOf(element))
		})
	}

	@Composable
	fun Compose() {
		lazyListState = rememberLazyListState()
		val mutateScope = rememberCoroutineScope()
		val controllerIDs = remember { mutableStateListOf<Long>() }
		var isLoading by remember { mutableStateOf(true) }

		if (isLoading) {
			Text("Loading...")
		} else {
			RenderList(controllerIDs)
		}

		TrackNestedStructListElements(list) {
			mutateScope.launch {
				controllerIDs.clear()
				controllerIDs.addAll(it.toList())
				isLoading = false
			}
		}
	}

	@Composable
	protected open fun RenderList(controllerIDs: List<Long>) {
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
					items(controllerIDs, key = { it }) { controllerID ->
						RenderOuterRow(controllerID, scrollState)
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
	protected fun RenderOuterRow(controllerID: Long, scrollState: ScrollState) {
		Row(modifier = Modifier.horizontalScroll(scrollState)) {
			RenderInnerRow(list.createConnectionToElement(controllerID, getElementView()))
		}
	}

	@Composable
	protected fun RenderInnerRow(element: BitClientStruct) {
		Row {
			for (column in columns) {
				Column(modifier = column.modifier.align(alignment = Alignment.CenterVertically)) {
					column.content(this, element)
				}
			}
			for (button in rightButtons) {
				Column(modifier = button.modifier.align(alignment = Alignment.CenterVertically)) {
					button.content(this, element)
				}
			}
		}

		TrackStruct(element)
	}

	protected abstract fun getElementView(): BitStructConnectionView

	class Column(
		val title: String,
		val modifier: Modifier,
		val content: @Composable ColumnScope.(element: BitClientStruct) -> Unit
	)

	class RightButton(
		val modifier: Modifier,
		val content: @Composable ColumnScope.(element: BitClientStruct) -> Unit
	)

	typealias BottomButton = @Composable RowScope.() -> Unit

	companion object {

		@Composable
		fun <T> ComposeFromParent(
			parent: BitClientStruct, fieldName: String, view: BitStructListConnectionView<T>,
			myConstructor: (BitClientStructList<T>) -> StructListOverview<T>
		) {
			val mutateScope = rememberCoroutineScope()
			var list by remember { mutableStateOf<BitClientStructList<T>?>(null)}

			list?.let { myConstructor(it).Compose() }

			ChildStructList(mutateScope, parent, null, fieldName, view) { list = it }
		}

		val DELETE_ICON_COLOR = IconButtonColors(
			containerColor = Color(200, 100, 100),
			contentColor = Color.White,
			disabledContainerColor = Color.Transparent,
			disabledContentColor = Color.Gray,
		)
	}
}
