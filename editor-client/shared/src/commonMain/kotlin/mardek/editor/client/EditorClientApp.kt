package mardek.editor.client

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.kwik.BikClient
import mardek.editor.EDITOR_APPLICATION_PROTOCOL_NAME
import mardek.editor.client.area.AreaContentTabs
import mardek.editor.client.audio.AudioContentTabs
import mardek.editor.client.audio.EditorAudioPlayer
import mardek.editor.client.battle.BattleContentTabs
import mardek.editor.client.characters.CharactersContentTabs
import mardek.editor.view.EditorView
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.file.MainTabs
import mardek.editor.client.inventory.ItemsContentTabs
import mardek.editor.client.navbar.EditorClientNavbar
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.particle.ParticleTabs
import mardek.editor.client.portrait.PortraitContentTabs
import mardek.editor.client.skills.SkillsContentTabs
import mardek.editor.client.stats.StatsContentTabs
import mardek.editor.client.ui.UiTabs
import mardek.editor.client.util.BcSpriteCoder
import mardek.editor.view.ContentView
import mardek.editor.view.area.AreaContentView
import mardek.editor.view.audio.AudioContentView
import mardek.editor.view.battle.BattleContentView
import mardek.editor.view.inventory.ItemsContentView
import mardek.editor.view.portrait.PortraitContentView
import mardek.editor.view.skills.SkillsContentView
import mardek.editor.view.stats.StatsContentView
import mardek.editor.view.ui.FontsView
import mardek.editor.view.ui.UiSpritesView
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.net.URI
import java.util.UUID

@Composable
fun App(wrappedContent: BitClientStruct, testRunState: TestRunState) {
    val mutateScope = rememberCoroutineScope()
    var content by remember { mutableStateOf<BitClientStruct?>(null) }

    content?.let { InnerApp(wrappedContent, it, testRunState) }

    TrackStruct(wrappedContent)
    ChildStruct(mutateScope, wrappedContent, null, "content", ContentView.content) {
        content = it
    }
}

@Composable
private fun InnerApp(
    wrappedContent: BitClientStruct,
    content: BitClientStruct,
    testRunState: TestRunState,
) {
    val mutateScope = rememberCoroutineScope()
    var statsContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var itemsContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var areaContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var skillsContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var battleContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var portraitsContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var audioContent by remember { mutableStateOf<BitClientStruct?>(null) }
    var fonts by remember { mutableStateOf<BitClientStruct?>(null) }
    var uiSprites by remember { mutableStateOf<BitClientStruct?>(null) }
    var bcCoder by remember { mutableStateOf<BcSpriteCoder?>(null) }
    val audioPlayer = remember { EditorAudioPlayer()  }

    var currentTab by remember { mutableStateOf(NavbarTab.Exporting) }
    Column(modifier = Modifier.fillMaxWidth()) {
        EditorClientNavbar(currentTab) { currentTab = it }

        val finalStatsContent = statsContent
        val finalItemsContent = itemsContent
        val finalAreaContent = areaContent
        val finalSkillsContent = skillsContent
        val finalBattleContent = battleContent
        val finalPortraitsContent = portraitsContent
        val finalAudioContent = audioContent
        val finalSprites = uiSprites
        val finalFonts = fonts
        val finalBcSampler = bcCoder
        if (
            finalStatsContent != null && finalItemsContent != null && finalSkillsContent != null &&
            finalBattleContent != null && finalAudioContent != null && finalPortraitsContent != null &&
            finalBcSampler != null && finalSprites != null && finalFonts != null && finalAreaContent != null
        ) {
            val context = EditorClientContext(
                contentWrapper = wrappedContent,
                content = content,
                statsContent = finalStatsContent,
                itemsContent = finalItemsContent,
                areaContent = finalAreaContent,
                skillsContent = finalSkillsContent,
                battleContent = finalBattleContent,
                portraitsContent = finalPortraitsContent,
                audioContent = finalAudioContent,
                uiSprites = finalSprites,
                fonts = finalFonts,
                bcSpriteCoder = finalBcSampler,
                audioPlayer = audioPlayer,
            )
            MainTabs(context, currentTab, testRunState)
            StatsContentTabs(context, currentTab)
            ItemsContentTabs(context, currentTab)
            AreaContentTabs(context, currentTab)
            SkillsContentTabs(context, currentTab)
            BattleContentTabs(context, currentTab)
            CharactersContentTabs(context, currentTab)
            ParticleTabs(context, currentTab)
            PortraitContentTabs(context, currentTab)
            AudioContentTabs(context, currentTab)
            UiTabs(context, currentTab)
        }
    }

    ChildStruct(mutateScope, content, null, "stats", StatsContentView.statsContent) {
        statsContent = it
    }
    ChildStruct(mutateScope, content, null, "items", ItemsContentView.itemsContent) {
        itemsContent = it
    }
    ChildStruct(mutateScope, content, null, "areas", AreaContentView.full) {
        areaContent = it
    }
    ChildStruct(mutateScope, content, null, "skills", SkillsContentView.full) {
        skillsContent = it
    }
    ChildStruct(mutateScope, content, null, "battle", BattleContentView.view) {
        battleContent = it
    }
    ChildStruct(mutateScope, content, null, "portraits", PortraitContentView.full) {
        portraitsContent = it
    }
    ChildStruct(mutateScope, content, null, "audio", AudioContentView.audioContent) {
        audioContent = it
    }
    ChildStruct(mutateScope, content, null, "ui", UiSpritesView.all) {
        uiSprites = it
    }
    ChildStruct(mutateScope, content, null, "fonts", FontsView.fonts) {
        fonts = it
    }

    LaunchedEffect(Unit) { bcCoder = BcSpriteCoder.create() }

    DisposableEffect(Unit) {
        onDispose { bcCoder?.destroy() }
    }
    DisposableEffect(audioPlayer) {
        onDispose { audioPlayer.destroy() }
    }
}

fun launchEditorClientConnection(
    isNew: Boolean, propertiesFile: File = EditorClientProperties.FILE
): BitClientStruct {
    val properties = EditorClientProperties.load(propertiesFile)
    return BikClient.connect(
        URI("https://${properties.serverIp}:${properties.serverPort}"),
        EDITOR_APPLICATION_PROTOCOL_NAME,
        EditorView.root,
        1,
        EditorClientProtocol(EditorClientProtocol.createDefaultTrustStore()) { output, input ->
            val dataOutput = DataOutputStream(output)
            dataOutput.writeLong(properties.password.mostSignificantBits)
            dataOutput.writeLong(properties.password.leastSignificantBits)
            dataOutput.flush()

            if (isNew) {
                val dataInput = DataInputStream(input)
                properties.password = UUID(dataInput.readLong(), dataInput.readLong())
                properties.save(propertiesFile)
            }
        }
    )!!
}
