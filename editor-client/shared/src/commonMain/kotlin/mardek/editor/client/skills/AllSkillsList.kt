package mardek.editor.client.skills

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientReferenceCollection
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.connection.BitClientStructList
import kotlinx.coroutines.launch
import mardek.content.skill.ActiveSkill
import mardek.content.skill.PassiveSkill
import mardek.content.skill.ReactionSkill
import mardek.content.skill.Skill
import mardek.content.skill.SkillClass
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.info.BitserText
import mardek.editor.client.component.sprite.ShowBcSprite
import mardek.editor.client.component.tracking.ChildStructList
import mardek.editor.client.component.tracking.TrackNestedStructListElements
import mardek.editor.client.template.ReferenceCollectionOverview
import mardek.editor.view.skills.ActiveSkillView
import mardek.editor.view.skills.PassiveSkillView
import mardek.editor.view.skills.ReactionSkillView
import mardek.editor.view.skills.SkillClassView

class AllSkillsList(
	collection: BitClientReferenceCollection<Skill>,
	private val context: EditorClientContext,
) : ReferenceCollectionOverview<Skill>(collection) {

	init {
		columns.add(Column(
			title = "Element",
			modifier = Modifier.width(100.dp),
		) { skill, _ ->
			ShowBcSprite(
				context.bcSpriteCoder,
				skill.element.thickSprite,
				Modifier.size(60.dp).align(Alignment.CenterHorizontally),
				"Element icon of ${skill.name}",
			)
		})
		columns.add(Column(
			title = "Name",
			modifier = Modifier.width(200.dp).padding(start = 25.dp),
		) { skill, _ ->
			BitserText(skill.name)
		})
		columns.add(Column(
			title = "Type",
			modifier = Modifier.width(150.dp),
		) { skill, _ ->
			if (skill is PassiveSkill) BitserText("Passive")
			if (skill is ReactionSkill) BitserText(skill.type.name)
			if (skill is ActiveSkill) BitserText("Active")
		})

		sources.add(Source(
			context.skillsContent, null, "passiveSkills",
			PassiveSkillView.flatList,
		))
		sources.add(Source(
			context.skillsContent, null, "reactionSkills",
			ReactionSkillView.flatList,
		))
		indirectSources.add(IndirectSource(
			::ActiveSkillsSource, null, "actions",
			ActiveSkillView.flatList,
		))
	}

	@Composable
	private fun ActiveSkillsSource(): List<BitClientStruct>? {
		val mutateScope = rememberCoroutineScope()
		var nullableClassesList by remember { mutableStateOf<BitClientStructList<SkillClass>?>(null) }
		var nullableClassesControllerIDs by remember { mutableStateOf<LongArray?>(null) }
		var nullableClasses by remember { mutableStateOf<List<BitClientStruct>?>(null) }

		ChildStructList(
			mutateScope, context.skillsContent,
			null, "classes", SkillClassView.mainList,
		) { nullableClassesList = it }

		nullableClassesList?.let { classesList ->
			TrackNestedStructListElements(classesList) {
				mutateScope.launch { nullableClassesControllerIDs = it }
			}

			LaunchedEffect(nullableClassesControllerIDs) {
				nullableClassesControllerIDs?.let { classesControllerIDs ->
					nullableClasses = classesControllerIDs.map { controllerID ->
						classesList.createConnectionToElement(controllerID, SkillClassView.actionsOnly)
					}
				}
			}
		}

		return nullableClasses
	}

	override fun createSourceOptionText(option: Skill) = option.name
}
