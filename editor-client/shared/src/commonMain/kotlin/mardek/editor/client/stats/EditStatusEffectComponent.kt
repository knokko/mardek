package mardek.editor.client.stats

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.knokko.bitser.connection.BitClientStruct
import kotlinx.coroutines.launch
import mardek.editor.client.EditorClientContext
import mardek.editor.client.component.EditComponents
import mardek.editor.client.component.tracking.DedicatedStructsSaveButtons
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.particle.ParticleEmitterOverview
import mardek.editor.client.template.FlatStructListOverview
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.stats.ElementView
import mardek.editor.view.stats.StatModifierView
import mardek.editor.view.stats.StatusEffectView

@Composable
fun EditStatusEffectComponent(effect: BitClientStruct, context: EditorClientContext, goBack: () -> Unit) {
	val scrollState = rememberScrollState()
	val mutateScope = rememberCoroutineScope()
	var canSave by remember { mutableStateOf(false) }
	var showEmitters by remember { mutableStateOf(false) }
	var damagePerTurn by remember { mutableStateOf<BitClientStruct?>(null) }
	var damageWhileWalking by remember { mutableStateOf<BitClientStruct?>(null) }
	var skipTurn by remember { mutableStateOf<BitClientStruct?>(null) }

	if (showEmitters) {
		FlatStructListOverview.ComposeFromParent(effect, "particleEmitters", ParticleEmitterView.list) {
			ParticleEmitterOverview(it, context) { showEmitters = false }
		}
	} else {
		Column(modifier = Modifier.fillMaxHeight()) {
			Box(modifier = Modifier.weight(1f)) {
				Column(modifier = Modifier.fillMaxHeight().verticalScroll(scrollState)) {
					EditComponents.HeaderRow("Info")
					EditComponents.BcSpriteRow(
						effect, "icon",
						"Icon", 64.dp, context.bcSpriteCoder,
					)
					EditComponents.TextFieldRow(
						effect, "abbreviation",
						"Abbreviation", 100.dp,
					)
					EditComponents.TextFieldRow(
						effect, "name",
						"Name", 200.dp,
					)
					EditComponents.TextFieldRow(
						effect, "shortName",
						"Shorter name", 150.dp,
					)
					EditComponents.CheckboxRow(
						effect, "isPositive", "Is positive"
					)

					EditComponents.HeaderRow("Persistence")
					EditComponents.CheckboxRow(
						effect, "disappearsAfterCombat", "Disappears after combat"
					)
					EditComponents.IntFieldRow(
						effect, "disappearChancePerTurn",
						"Chance to disappear at the start of a turn", 50.dp, "%",
					)
					EditComponents.IntFieldRow(
						effect, "disappearAfterHitChance",
						"Chance to disappear after receiving a melee attack", 50.dp, "%",
					)

					EditComponents.HeaderRow("Effects")
					EditComponents.OptionalChildStruct(
						effect, "damagePerTurn", "Damage or healing per turn",
						StatusEffectView.operationToggleDamagePerTurn,
						StatusEffectView.damagePerTurn,
						damagePerTurn, { damagePerTurn = it },
					) { EditDamagePerTurnComponent(it, context) }
					EditComponents.OptionalChildStruct(
						effect, "damageWhileWalking", "Damage while walking",
						StatusEffectView.operationToggleDamageWhileWalking,
						StatusEffectView.damageWhileWalking,
						damageWhileWalking, { damageWhileWalking = it },
						::EditDamageWhileWalkingComponent,
					)
					EditComponents.FloatFieldRow(
						effect, "meleeDamageModifier",
						"Melee damage modifier", 50.dp, "(1.0 for Berserk)",
					)
					EditComponents.FloatFieldRow(
						effect, "meleeDamageReduction",
						"Melee damage reduction", 50.dp, "(0.5 for Shield)",
					)
					EditComponents.FloatFieldRow(
						effect, "rangedDamageReduction",
						"Ranged/magic damage reduction", 50.dp, "(0.5 for M. Shield)",
					)
					EditComponents.ReferenceDropdownRow(
						effect, "nullifiesElement", "Nullifies", 100.dp,
						context.statsContent, "elements", ElementView.flatList,
					) { it.properName }
					EditComponents.ReferenceDropdownRow(
						effect, "elementShell", "Shell", 100.dp,
						context.statsContent, "elements", ElementView.flatList,
					) { it.properName }
					EditComponents.IntFieldRow(
						effect, "missChance",
						"Reduces hit chance by", 50.dp, "%",
					)
					EditComponents.CheckboxRow(
						effect, "blocksRangedSkills",
						"Prevents target from casting magic/ranged skills",
					)
					EditComponents.CheckboxRow(
						effect, "blocksMeleeSkills",
						"Prevents target from using melee skills",
					)
					EditComponents.CheckboxRow(
						effect, "blocksBasicAttacks",
						"Prevents target from using basic attacks",
					)
					EditComponents.CheckboxRow(
						effect, "isConfusing",
						"Confusion",
					)
					EditComponents.CheckboxRow(
						effect, "isZombie",
						"Zombie",
					)
					EditComponents.IntFieldRow(
						effect, "extraTurns",
						"Extra turns", 50.dp, "per round",
					)
					EditComponents.CheckboxRow(
						effect, "isReckless",
						"Randomly basic-attacks",
					)
					EditComponents.CheckboxRow(
						effect, "canWaterBreathe",
						"Water breathing",
					)
					EditComponents.CheckboxRow(
						effect, "hasBarskin",
						"Barskin",
					)
					EditComponents.CheckboxRow(
						effect, "isAstralForm",
						"Astral form",
					)
					EditComponents.InlineStructList(
						effect, "statModifiers", "Stat modifiers", 450.dp,
						StatModifierView.list, ::StatModifierList,
					)
					EditResistancesComponent(effect, "resistances", context)
					EditComponents.OptionalChildStruct(
						effect, "skipTurn", "Chance to skip turns",
						StatusEffectView.operationToggleSkipTurn,
						StatusEffectView.skipTurn,
						skipTurn, { skipTurn = it },
					) { EditSkipTurnComponent(it, context) }

					EditComponents.HeaderRow("Miscellaneous")
					EditComponents.ColorFieldsRow(
						effect, "innerTextColor", "Inner text color"
					)
					EditComponents.ColorFieldsRow(
						effect, "outerTextColor", "Outer text color"
					)
					Row {
						Button(
							onClick = { showEmitters = true },
							enabled = !canSave,
						) { Text("Particle emitters...") }
					}
				}
			}

			Row { DedicatedStructsSaveButtons(arrayOf(
				effect, damagePerTurn, damageWhileWalking, skipTurn
			), goBack) }
		}
	}

	TrackStruct(effect)
	DisposableEffect(effect) {
		val subscription = effect.subscribeCanSave { mutateScope.launch { canSave = it } }
		onDispose { effect.cancelSubscription(subscription) }
	}
}

@Composable
private fun EditDamagePerTurnComponent(damage: BitClientStruct, context: EditorClientContext) {
	EditComponents.FloatFieldRow(
		damage, "hpFraction", "HP fraction", 50.dp,
		"(e.g. 0.05 for poison or -0.1 for regeneration)"
	)
	EditComponents.ReferenceDropdownRow(
		damage, "element", "Damage element", 150.dp,
		context.statsContent, "elements", ElementView.flatList,
	) { it.properName }
	EditComponents.ReferenceDropdownRow(
		damage, "particleEffect", "Particle effect", 200.dp,
		context.battleContent, "particles", ParticleView.flatList,
	) { it.name }
	EditComponents.ColorFieldsRow(damage, "blinkColor", "Blink color")
}

@Composable
private fun EditDamageWhileWalkingComponent(damage: BitClientStruct) {
	EditComponents.IntFieldRow(
		damage, "period", "Period", 50.dp, "steps"
	)
	EditComponents.FloatFieldRow(
		damage, "hpFraction", "HP fraction", 50.dp,
		"(e.g. 0.02 for poison)"
	)
	EditComponents.ColorFieldsRow(damage, "blinkColor", "Blink color")
}

@Composable
private fun EditSkipTurnComponent(skipTurn: BitClientStruct, context: EditorClientContext) {
	EditComponents.IntFieldRow(skipTurn, "chance", "Chance", 50.dp, "%")
	EditComponents.ColorFieldsRow(skipTurn, "blinkColor", "Blink color")
	EditComponents.ReferenceDropdownRow(
		skipTurn, "particleEffect", "Particle effect", 200.dp,
		context.battleContent, "particles", ParticleView.flatList,
	) { it.name }
}
