package mardek.editor.client

import com.github.knokko.bitser.connection.BitClientStruct
import mardek.content.battle.BattleContent
import mardek.editor.client.audio.EditorAudioPlayer
import mardek.editor.client.util.BcSpriteCoder

class EditorClientContext(
	val contentWrapper: BitClientStruct,
	val content: BitClientStruct,
	val statsContent: BitClientStruct,
	val itemsContent: BitClientStruct,
	val areaContent: BitClientStruct,
	val skillsContent: BitClientStruct,
	val battleContent: BitClientStruct,
	val audioContent: BitClientStruct,
	val portraitsContent: BitClientStruct,
	val fonts: BitClientStruct,
	val uiSprites: BitClientStruct,
	val bcSpriteCoder: BcSpriteCoder,
	val audioPlayer: EditorAudioPlayer,
)
