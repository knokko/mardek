package mardek.editor.client.util

import org.lwjgl.system.MemoryStack.stackPush
import org.lwjgl.system.MemoryUtil.memUTF8
import org.lwjgl.util.nfd.NFDFilterItem
import org.lwjgl.util.nfd.NativeFileDialog.NFD_CANCEL
import org.lwjgl.util.nfd.NativeFileDialog.NFD_GetError
import org.lwjgl.util.nfd.NativeFileDialog.NFD_Init
import org.lwjgl.util.nfd.NativeFileDialog.NFD_OKAY
import org.lwjgl.util.nfd.NativeFileDialog.NFD_OpenDialog
import java.io.File
import java.nio.ByteBuffer

object NativeFilePicker {

	init {
		NFD_Init()
	}

	fun openDialog(friendlyTypeName: String, typeExtensions: Array<String>): File? {
		stackPush().use { stack ->
			val filters = NFDFilterItem.calloc(1, stack)
			filters.get(0).name(stack.UTF8(friendlyTypeName))
			filters.get(0).spec(stack.UTF8(typeExtensions.joinToString(",")))

			val selectedFilePath = stack.callocPointer(1)
			val code = NFD_OpenDialog(selectedFilePath, filters, null as ByteBuffer?)
			if (code == NFD_OKAY) {
				val filePath = memUTF8(selectedFilePath.get(0))
				return File(filePath)
			}
			if (code == NFD_CANCEL) {
				return null
			}

			throw RuntimeException("NFD_OpenDialog failed with ${NFD_GetError()}")
		}
	}

	fun openImageDialog() = openDialog("Image", arrayOf("png", "jpg", "jpeg"))

	fun openAudioDialog() = openDialog("Audio", arrayOf("ogg"))
}
