package mardek.editor.server

import com.github.knokko.bitser.connection.BitServerOperationRegistry
import com.github.knokko.bitser.kwik.BikServer
import mardek.editor.EDITOR_APPLICATION_PROTOCOL_NAME
import mardek.editor.server.operation.OperationCreateArmor
import mardek.editor.server.operation.OperationCreateGem
import mardek.editor.server.operation.OperationCreateGrenade
import mardek.editor.view.EditorView
import mardek.editor.server.operation.OperationCreateItemType
import mardek.editor.server.operation.OperationCreatePotion
import mardek.editor.server.operation.OperationCreateSimpleItem
import mardek.editor.server.operation.OperationCreateWeapon
import mardek.editor.server.operation.OperationSyncForExport
import mardek.editor.view.ItemTypeView
import mardek.editor.view.ItemView

fun main(args: Array<String>) {
	val wrappedContent = loadContent()
	val properties = EditorServerProperties.load()
	val accounts = EditorServerAccounts.load()
	if (args.contains("do-not-save-accounts")) accounts.shouldSkipSaving = true

	val operationRegistry = BitServerOperationRegistry()
	operationRegistry.implement(EditorView.operationSyncForExport, ::OperationSyncForExport)
	operationRegistry.implement(ItemTypeView.operationAdd, ::OperationCreateItemType)
	operationRegistry.implement(ItemView.operationAddSimpleItem, ::OperationCreateSimpleItem)
	operationRegistry.implement(ItemView.operationAddWeapon, ::OperationCreateWeapon)
	operationRegistry.implement(ItemView.operationAddArmor, ::OperationCreateArmor)
	operationRegistry.implement(ItemView.operationAddGem, ::OperationCreateGem)
	operationRegistry.implement(ItemView.operationAddPotion, ::OperationCreatePotion)
	operationRegistry.implement(ItemView.operationAddGrenade, ::OperationCreateGrenade)
	operationRegistry.finishRegistration()

	BikServer.run(
		EditorServerProtocol(properties, accounts),
		EDITOR_APPLICATION_PROTOCOL_NAME,
		wrappedContent,
		listOf(EditorView.root),
		operationRegistry
	)

	saveContent(wrappedContent)
	accounts.save()
}
