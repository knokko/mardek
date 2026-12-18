package mardek.editor.view.audio

import com.github.knokko.bitser.connection.BitFlatStructView
import com.github.knokko.bitser.connection.BitStructConnectionView
import com.github.knokko.bitser.connection.BitStructListConnectionView
import com.github.knokko.bitser.connection.BitStructListOperation
import mardek.content.BITSER
import mardek.content.audio.MusicTrack

object MusicTrackView {

	val flatList: BitStructListConnectionView<MusicTrack>
	val full = BitStructConnectionView(1, BITSER.getProtocol(MusicTrack::class.java))
	val mainList: BitStructListConnectionView<MusicTrack>
	val nameOnlyReference = BitStructConnectionView(
		2, BITSER.getProtocol(MusicTrack::class.java)
	)

	val operationAdd: BitStructListOperation<MusicTrack>

	init {
		val nameOnly = BitFlatStructView(BITSER.getProtocol(MusicTrack::class.java))
		nameOnly.markSimpleField(null, "displayName")
		nameOnly.finishRegistration()

		flatList = BitStructListConnectionView(2, nameOnly.protocol, nameOnly)
		flatList.finishRegistration()

		full.markSimpleField(null, "displayName", true, true)
		full.markSimpleField(null, "fileName", true, false)
		full.markSimpleField(null, "loopAfter", true, true)
		full.markStructReferenceField(
			null, "category",
			listOf(nameOnlyReference), true, true
		)
		full.finishRegistration()

		mainList = BitStructListConnectionView(1, full.protocol, null)
		mainList.addElementsView(full)
		operationAdd = mainList.addOperation()
		mainList.finishRegistration()

		nameOnlyReference.markSimpleField(null, "displayName", true, false)
		nameOnlyReference.finishRegistration()
	}
}
