package mardek.editor.client.audio

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.StructListOverview
import mardek.editor.view.audio.MusicCategoryView
import mardek.editor.view.audio.MusicTrackView
import mardek.editor.view.audio.SoundEffectView

@Composable
fun AudioContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.MusicTracks) StructListOverview.ComposeFromParent(
		context.audioContent, "musicTracks", MusicTrackView.mainList
	) { MusicTrackOverview(it, context) }
	if (currentTab == NavbarTab.MusicCategories) StructListOverview.ComposeFromParent(
		context.audioContent, "musicCategories", MusicCategoryView.mainList
	) { MusicCategoryOverview(it, context) }
	if (currentTab == NavbarTab.SoundEffects) StructListOverview.ComposeFromParent(
		context.audioContent, "effects", SoundEffectView.mainList
	) { SoundEffectOverview(it, context) }
	if (currentTab == NavbarTab.FixedSoundEffects) FixedSoundEffectsTab(context)
}
