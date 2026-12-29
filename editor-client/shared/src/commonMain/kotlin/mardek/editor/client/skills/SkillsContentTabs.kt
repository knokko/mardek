package mardek.editor.client.skills

import androidx.compose.runtime.Composable
import mardek.editor.client.EditorClientContext
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.skills.PassiveSkillView
import mardek.editor.view.skills.ReactionSkillView
import mardek.editor.view.skills.SkillClassView

@Composable
fun SkillsContentTabs(context: EditorClientContext, currentTab: NavbarTab) {
	if (currentTab == NavbarTab.SkillClasses) FlatStructListOverview.ComposeFromParent(
		context.skillsContent, "classes", SkillClassView.mainList
	) { SkillClassOverview(it, context) }
	if (currentTab == NavbarTab.ReactionSkills) FlatStructListOverview.ComposeFromParent(
		context.skillsContent, "reactionSkills", ReactionSkillView.mainList
	) { ReactionSkillOverview(it, context) }
	if (currentTab == NavbarTab.PassiveSkills) FlatStructListOverview.ComposeFromParent(
		context.skillsContent, "passiveSkills", PassiveSkillView.mainList
	) { PassiveSkillOverview(it, context) }
}
