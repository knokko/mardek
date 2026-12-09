package mardek.editor.client

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.github.knokko.bitser.connection.BitClientStruct
import com.github.knokko.bitser.kwik.BikClient
import mardek.editor.EDITOR_APPLICATION_PROTOCOL_NAME
import mardek.editor.view.EditorView
import mardek.editor.client.component.tracking.ChildStruct
import mardek.editor.client.component.tracking.TrackStruct
import mardek.editor.client.file.FileTabs
import mardek.editor.client.inventory.ItemsContentTabs
import mardek.editor.client.navbar.EditorClientNavbar
import mardek.editor.client.navbar.NavbarTab
import mardek.editor.client.stats.StatsContentTabs
import mardek.editor.client.util.BcSpriteCoder
import mardek.editor.view.ContentView
import mardek.editor.view.inventory.ItemsContentView
import mardek.editor.view.stats.StatsContentView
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
    var bcCoder by remember { mutableStateOf<BcSpriteCoder?>(null) }

    var currentTab by remember { mutableStateOf(NavbarTab.Exporting) }
    Column(modifier = Modifier.fillMaxWidth()) {
        EditorClientNavbar(currentTab) { currentTab = it }

        val finalStatsContent = statsContent
        val finalItemsContent = itemsContent
        val finalBcSampler = bcCoder
        if (finalStatsContent != null && finalItemsContent != null && finalBcSampler != null) {
            val context = EditorClientContext(
                contentWrapper = wrappedContent,
                content = content,
                statsContent = finalStatsContent,
                itemsContent = finalItemsContent,
                bcSpriteCoder = finalBcSampler,
            )
            StatsContentTabs(context, currentTab)
            ItemsContentTabs(context, currentTab)
            FileTabs(context, currentTab, testRunState)
        }
    }

    ChildStruct(mutateScope, content, null, "stats", StatsContentView.statsContent) {
        statsContent = it
    }
    ChildStruct(mutateScope, content, null, "items", ItemsContentView.itemsContent) {
        itemsContent = it
    }

    LaunchedEffect(Unit) { bcCoder = BcSpriteCoder.create() }

    DisposableEffect(Unit) {
        onDispose { bcCoder?.destroy() }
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
