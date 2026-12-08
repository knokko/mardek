package mardek.editor.client.util

import com.github.knokko.boiler.BoilerInstance
import com.github.knokko.boiler.builders.BoilerBuilder
import com.github.knokko.boiler.commands.SingleTimeCommands
import com.github.knokko.boiler.descriptors.DescriptorCombiner
import com.github.knokko.boiler.descriptors.DescriptorSetLayoutBuilder
import com.github.knokko.boiler.descriptors.DescriptorUpdater
import com.github.knokko.boiler.descriptors.VkbDescriptorSetLayout
import com.github.knokko.boiler.images.ImageBuilder
import com.github.knokko.boiler.memory.MemoryCombiner
import com.github.knokko.boiler.synchronization.ResourceUsage
import com.github.knokko.boiler.utilities.BoilerMath.nextMultipleOf
import com.github.knokko.compressor.Bc1Compressor
import com.github.knokko.compressor.Bc7Compressor
import com.github.knokko.compressor.Bc7Compressor.FLAGS_DEFAULT_SLOWEST
import mardek.content.sprite.BcSprite
import org.lwjgl.system.MemoryStack.stackPush
import org.lwjgl.system.MemoryUtil.memCalloc
import org.lwjgl.system.MemoryUtil.memFree
import org.lwjgl.vulkan.VK10.*
import org.lwjgl.vulkan.VkPushConstantRange
import java.lang.Math.toIntExact

class BcSpriteCoder(
	private val boiler: BoilerInstance,
	private val sampler: Long,
	private val descriptorSetLayout: VkbDescriptorSetLayout,
	private val pipelineLayout: Long,
	private val pipeline: Long,
) {

	fun sample(sprite: BcSprite): ByteArray {
		val descriptorCombiner = DescriptorCombiner(boiler)
		val descriptorSet = descriptorCombiner.addMultiple(descriptorSetLayout, 1)
		val descriptorPool = descriptorCombiner.build("BcSampleDescriptorPool")

		val memoryCombiner = MemoryCombiner(boiler, "BcSampleMemory")

		val vkFormat = when (sprite.version) {
			1 -> VK_FORMAT_BC1_RGBA_SRGB_BLOCK
			4 -> VK_FORMAT_BC4_UNORM_BLOCK
			7 -> VK_FORMAT_BC7_SRGB_BLOCK
			else -> throw IllegalArgumentException("Unknown sprite version ${sprite.version}")
		}
		val vkImage = memoryCombiner.addImage(ImageBuilder(
			"BcSprite", sprite.width, sprite.height
		).texture().format(vkFormat), 0.5f)
		val sourceBuffer = memoryCombiner.addMappedBuffer(
			sprite.data!!.size.toLong(), 16L, VK_BUFFER_USAGE_TRANSFER_SRC_BIT
		)
		val resultBuffer = memoryCombiner.addMappedBuffer(
			4L * sprite.width * sprite.height,
			boiler.deviceProperties.limits().minStorageBufferOffsetAlignment(),
			VK_BUFFER_USAGE_STORAGE_BUFFER_BIT
		)
		val resultArray = ByteArray(toIntExact(resultBuffer.size))
		val memoryBlock = memoryCombiner.build(true)

		sourceBuffer.byteBuffer().put(sprite.data!!)

		SingleTimeCommands.submit(boiler, "SampleBc") { recorder ->
			val descriptorUpdater = DescriptorUpdater(recorder.stack, 2)
			descriptorUpdater.writeImage(
				0, descriptorSet[0], 0, vkImage.vkImageView, sampler
			)
			descriptorUpdater.writeStorageBuffer(
				1, descriptorSet[0], 1, resultBuffer
			)
			descriptorUpdater.update(boiler)

			recorder.transitionLayout(vkImage, null, ResourceUsage.TRANSFER_DEST)
			recorder.copyBufferToImage(vkImage, sourceBuffer)
			recorder.transitionLayout(
				vkImage,
				ResourceUsage.TRANSFER_DEST,
				ResourceUsage.shaderRead(VK_PIPELINE_STAGE_COMPUTE_SHADER_BIT),
			)
			vkCmdBindPipeline(recorder.commandBuffer, VK_PIPELINE_BIND_POINT_COMPUTE, pipeline)
			recorder.bindComputeDescriptors(pipelineLayout, descriptorSet[0])
			vkCmdPushConstants(
				recorder.commandBuffer, pipelineLayout, VK_SHADER_STAGE_COMPUTE_BIT, 0,
				recorder.stack.ints(sprite.width, sprite.height),
			)
			vkCmdDispatch(
				recorder.commandBuffer,
				nextMultipleOf(sprite.width, 8) / 8,
				nextMultipleOf(sprite.height, 8) / 8,
				1,
			)
			recorder.bufferBarrier(
				resultBuffer,
				ResourceUsage.computeBuffer(VK_ACCESS_SHADER_WRITE_BIT),
				ResourceUsage.HOST_READ,
			)
		}.destroy()

		resultBuffer.byteBuffer().get(resultArray)
		memoryBlock.destroy(boiler)
		vkDestroyDescriptorPool(boiler.vkDevice(), descriptorPool, null)

		return resultArray
	}

	fun encodeBC1(uncompressed: BcSprite): BcSprite {
		if (uncompressed.version != 0) throw IllegalArgumentException("Uncompressed sprite must have version 0")

		val sourceBuffer = memCalloc(uncompressed.data!!.size)
		sourceBuffer.put(0, uncompressed.data!!)

		val destinationSize = nextMultipleOf(uncompressed.width, 4) * nextMultipleOf(uncompressed.height, 4) / 2
		val destinationArray = ByteArray(destinationSize)

		Bc1Compressor.compressRgbaImageData(
			arrayOf(sourceBuffer),
			intArrayOf(uncompressed.width),
			intArrayOf(uncompressed.height),
			boiler,
		) { results -> results[0].get(destinationArray)}

		memFree(sourceBuffer)

		val result = BcSprite(
			width = uncompressed.width,
			height = uncompressed.height,
			version = 1,
			clamped = false,
			artificialOffset = 0,
			importName = "",
		)
		result.data = destinationArray
		return result
	}

	fun encodeBC7(uncompressed: BcSprite): BcSprite {
		if (uncompressed.version != 0) throw IllegalArgumentException("Uncompressed sprite must have version 0")

		val sourceBuffer = memCalloc(uncompressed.data!!.size)
		sourceBuffer.put(0, uncompressed.data!!)

		val destinationSize = nextMultipleOf(uncompressed.width, 4) * nextMultipleOf(uncompressed.height, 4)
		val destinationBuffer = memCalloc(destinationSize)

		Bc7Compressor.compressRgbaImageData(
			FLAGS_DEFAULT_SLOWEST,
			sourceBuffer,
			uncompressed.width,
			uncompressed.height,
			destinationBuffer,
		)

		memFree(sourceBuffer)
		val destinationArray = ByteArray(destinationSize)
		destinationBuffer.get(destinationArray)
		memFree(destinationBuffer)

		val result = BcSprite(
			width = uncompressed.width,
			height = uncompressed.height,
			version = 7,
			clamped = false,
			artificialOffset = 0,
			importName = "",
		)
		result.data = destinationArray
		return result
	}

	fun destroy() {
		vkDestroyPipeline(boiler.vkDevice(), pipeline, null)
		vkDestroyPipelineLayout(boiler.vkDevice(), pipelineLayout, null)
		vkDestroyDescriptorSetLayout(boiler.vkDevice(), descriptorSetLayout.vkDescriptorSetLayout, null)
		vkDestroySampler(boiler.vkDevice(), sampler, null)
		boiler.destroyInitialObjects()
	}

	companion object {
		fun create(): BcSpriteCoder {
			val boiler = BoilerBuilder(
				VK_API_VERSION_1_0, "BcSpriteSampler", 1
			).build()

			val sampler = boiler.images.createSimpleSampler(
				VK_FILTER_NEAREST,
				VK_SAMPLER_MIPMAP_MODE_NEAREST,
				VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_BORDER,
				"BcSpriteSampler",
			)
			val descriptorLayout = stackPush().use { stack ->
				val descriptorBuilder = DescriptorSetLayoutBuilder(stack, 2)
				descriptorBuilder.set(
					0, 0,
					VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER,
					VK_SHADER_STAGE_COMPUTE_BIT,
				)
				descriptorBuilder.set(
					1, 1,
					VK_DESCRIPTOR_TYPE_STORAGE_BUFFER,
					VK_SHADER_STAGE_COMPUTE_BIT,
				)
				descriptorBuilder.build(boiler, "BcSpriteSamplerDescriptorLayout")
			}

			val pipelineLayout = stackPush().use { stack ->
				val pushConstants = VkPushConstantRange.calloc(1, stack)
				pushConstants.get(0).set(VK_SHADER_STAGE_COMPUTE_BIT, 0, 8)
				boiler.pipelines.createLayout(
					pushConstants,
					"BcSpriteSamplerPipelineLayout",
					descriptorLayout.vkDescriptorSetLayout,
				)
			}

			val pipeline = boiler.pipelines.createComputePipeline(
				pipelineLayout,
				"mardek/editor/client/util/bc-sample.comp.spv",
				"BcSpriteSamplerPipeline"
			)
			return BcSpriteCoder(
				boiler = boiler,
				sampler = sampler,
				descriptorSetLayout = descriptorLayout,
				pipelineLayout = pipelineLayout,
				pipeline = pipeline,
			)
		}
	}
}
