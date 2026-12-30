package mardek.editor.client.characters

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.characters.CharacterClassView
import mardek.editor.view.characters.PlayableCharacterView

@Composable
fun CharactersContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.PlayableCharacters) FlatStructListOverview.ComposeFromParent(
		context.content, "playableCharacters", PlayableCharacterView.mainList
	) { PlayableCharacterOverview(it, context) }
	if (currentTab == NavbarTab.CharacterClasses) FlatStructListOverview.ComposeFromParent(
		context.statsContent, "classes", CharacterClassView.mainList
	) { CharacterClassOverview(it, context) }
}
