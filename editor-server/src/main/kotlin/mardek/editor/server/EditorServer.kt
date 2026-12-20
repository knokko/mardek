package mardek.editor.server

import com.github.knokko.bitser.connection.BitServerOperationRegistry
import com.github.knokko.bitser.kwik.BikServer
import mardek.editor.EDITOR_APPLICATION_PROTOCOL_NAME
import mardek.editor.server.operation.inventory.OperationCreateArmor
import mardek.editor.server.operation.inventory.OperationCreateGem
import mardek.editor.server.operation.inventory.OperationCreateGrenade
import mardek.editor.view.EditorView
import mardek.editor.server.operation.inventory.OperationCreateItemType
import mardek.editor.server.operation.inventory.OperationCreatePotion
import mardek.editor.server.operation.inventory.OperationCreateSimpleItem
import mardek.editor.server.operation.inventory.OperationCreateWeapon
import mardek.editor.server.operation.OperationSyncForExport
import mardek.editor.server.operation.audio.OperationCreateMusicCategory
import mardek.editor.server.operation.audio.OperationCreateMusicTrack
import mardek.editor.server.operation.audio.OperationCreateSoundEffect
import mardek.editor.server.operation.particle.OperationCreateParticle
import mardek.editor.server.operation.particle.OperationCreateParticleEmitter
import mardek.editor.server.operation.particle.OperationCreateParticleSprite
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterLinear
import mardek.editor.server.operation.particle.OperationMakeParticleEmitterRadial
import mardek.editor.server.operation.stats.OperationCreateCreatureType
import mardek.editor.server.operation.stats.OperationCreateElement
import mardek.editor.view.audio.MusicCategoryView
import mardek.editor.view.audio.MusicTrackView
import mardek.editor.view.audio.SoundEffectView
import mardek.editor.view.inventory.ItemTypeView
import mardek.editor.view.inventory.ItemView
import mardek.editor.view.particle.ParticleEmitterView
import mardek.editor.view.particle.ParticleSpriteView
import mardek.editor.view.particle.ParticleView
import mardek.editor.view.stats.CreatureTypeView
import mardek.editor.view.stats.ElementView

fun main(args: Array<String>) {
	val wrappedContent = loadContent()
	val properties = EditorServerProperties.load()
	val accounts = EditorServerAccounts.load()
	if (args.contains("do-not-save-accounts")) accounts.shouldSkipSaving = true

	val operationRegistry = BitServerOperationRegistry()
	operationRegistry.implement(EditorView.operationSyncForExport, ::OperationSyncForExport)

	operationRegistry.implement(CreatureTypeView.operationAdd, ::OperationCreateCreatureType)
	operationRegistry.implement(ElementView.operationAdd, ::OperationCreateElement)

	operationRegistry.implement(ItemTypeView.operationAdd, ::OperationCreateItemType)
	operationRegistry.implement(ItemView.operationAddSimpleItem, ::OperationCreateSimpleItem)
	operationRegistry.implement(ItemView.operationAddWeapon, ::OperationCreateWeapon)
	operationRegistry.implement(ItemView.operationAddArmor, ::OperationCreateArmor)
	operationRegistry.implement(ItemView.operationAddGem, ::OperationCreateGem)
	operationRegistry.implement(ItemView.operationAddPotion, ::OperationCreatePotion)
	operationRegistry.implement(ItemView.operationAddGrenade, ::OperationCreateGrenade)

	operationRegistry.implement(ParticleSpriteView.operationAdd, ::OperationCreateParticleSprite)
	operationRegistry.implement(ParticleView.operationAdd, ::OperationCreateParticle)
	operationRegistry.implement(ParticleEmitterView.operationAdd, ::OperationCreateParticleEmitter)
	operationRegistry.implement(ParticleEmitterView.operationMakeLinear, ::OperationMakeParticleEmitterLinear)
	operationRegistry.implement(ParticleEmitterView.operationMakeRadial, ::OperationMakeParticleEmitterRadial)

	operationRegistry.implement(MusicCategoryView.operationAdd, ::OperationCreateMusicCategory)
	operationRegistry.implement(MusicTrackView.operationAdd, ::OperationCreateMusicTrack)
	operationRegistry.implement(SoundEffectView.operationAdd, ::OperationCreateSoundEffect)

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
