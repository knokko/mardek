package mardek.editor.client.file

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.TestRunState
import mardek.editor.client.navbar.NavbarTab

@Composable
fun FileTabs(context: EditorClientContext, currentTab: NavbarTab, testRunState: TestRunState) {
	if (currentTab == NavbarTab.Exporting) ExportingMenu(context, testRunState)
}
