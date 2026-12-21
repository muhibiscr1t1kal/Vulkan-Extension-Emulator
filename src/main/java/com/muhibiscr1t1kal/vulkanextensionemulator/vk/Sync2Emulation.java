package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import com.muhibiscr1t1kal.vulkanextensionemulator.VulkanExtensionEmulator;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRSynchronization2;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkBufferMemoryBarrier;
import org.lwjgl.vulkan.VkBufferMemoryBarrier2;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDependencyInfo;
import org.lwjgl.vulkan.VkImageMemoryBarrier;
import org.lwjgl.vulkan.VkImageMemoryBarrier2;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkMemoryBarrier;
import org.lwjgl.vulkan.VkMemoryBarrier2;

public final class Sync2Emulation {
   private static boolean warnedHighStageBits;
   private static boolean warnedTimestampsDisabled;
   private static long barrierCount;

   private Sync2Emulation() {
   }

   public static boolean pipelineBarrier(VkCommandBuffer cmd, VkDependencyInfo info) {
      if (cmd == null || info == null) {
         return false;
      }

      if (NativeCaps.sync2Barrier) {
         KHRSynchronization2.vkCmdPipelineBarrier2KHR(cmd, info);
         return true;
      }

      boolean profiling = FrameProfiler.enabled();
      long start = profiling ? System.nanoTime() : 0L;

      try {
         try (MemoryStack stack = MemoryStack.stackPush()) {
            long srcStages = 0L;
            long dstStages = 0L;
            boolean presentTransition = false;

            VkMemoryBarrier2.Buffer memory2 = info.pMemoryBarriers();
            VkBufferMemoryBarrier2.Buffer buffers2 = info.pBufferMemoryBarriers();
            VkImageMemoryBarrier2.Buffer images2 = info.pImageMemoryBarriers();

            int memoryCount = memory2 == null ? 0 : memory2.remaining();
            int bufferCount = buffers2 == null ? 0 : buffers2.remaining();
            int imageCount = images2 == null ? 0 : images2.remaining();

            VkMemoryBarrier.Buffer memory = memoryCount == 0 ? null : VkMemoryBarrier.calloc(memoryCount, stack);
            VkBufferMemoryBarrier.Buffer buffers = bufferCount == 0 ? null : VkBufferMemoryBarrier.calloc(bufferCount, stack);
            VkImageMemoryBarrier.Buffer images = imageCount == 0 ? null : VkImageMemoryBarrier.calloc(imageCount, stack);

            for (int index = 0; index < memoryCount; index++) {
               VkMemoryBarrier2 source = memory2.get(index);
               srcStages |= source.srcStageMask();
               dstStages |= source.dstStageMask();

               memory.get(index).sType$Default()
                  .srcAccessMask((int) source.srcAccessMask())
                  .dstAccessMask((int) source.dstAccessMask());
            }

            for (int index = 0; index < bufferCount; index++) {
               VkBufferMemoryBarrier2 source = buffers2.get(index);
               srcStages |= source.srcStageMask();
               dstStages |= source.dstStageMask();

               buffers.get(index).sType$Default()
                  .srcAccessMask((int) source.srcAccessMask())
                  .dstAccessMask((int) source.dstAccessMask())
                  .srcQueueFamilyIndex(source.srcQueueFamilyIndex())
                  .dstQueueFamilyIndex(source.dstQueueFamilyIndex())
                  .buffer(source.buffer())
                  .offset(source.offset())
                  .size(source.size());
            }

            for (int index = 0; index < imageCount; index++) {
               VkImageMemoryBarrier2 source = images2.get(index);
               srcStages |= source.srcStageMask();
               dstStages |= source.dstStageMask();

               if (source.newLayout() == 1000001002) {
                  presentTransition = true;
               }

               VkImageSubresourceRange range = source.subresourceRange();

               images.get(index).sType$Default()
                  .srcAccessMask((int) source.srcAccessMask())
                  .dstAccessMask((int) source.dstAccessMask())
                  .oldLayout(source.oldLayout())
                  .newLayout(source.newLayout())
                  .srcQueueFamilyIndex(source.srcQueueFamilyIndex())
                  .dstQueueFamilyIndex(source.dstQueueFamilyIndex())
                  .image(source.image())
                  .subresourceRange()
                  .aspectMask(range.aspectMask())
                  .baseMipLevel(range.baseMipLevel())
                  .levelCount(range.levelCount())
                  .baseArrayLayer(range.baseArrayLayer())
                  .layerCount(range.layerCount());
            }

            checkHighBits(srcStages | dstStages);

            int srcStage = (int) srcStages;
            int dstStage = (int) dstStages;

            if (srcStage == 0) {
               srcStage = 1;
            }

            if (dstStage == 0) {
               dstStage = 8192;
            }

            if (presentTransition && memoryCount == 0 && bufferCount == 0 && imageCount == 1) {
               dstStage = PresentBarrierNarrowing.narrowDstStage(dstStage, srcStage, 1000001002);
            }

            Trace.barrier(srcStage, dstStage, memoryCount, bufferCount, imageCount);

            int srcAccess = memoryCount > 0 ? memory.get(0).srcAccessMask() : 0;
            int dstAccess = memoryCount > 0 ? memory.get(0).dstAccessMask() : 0;

            if (BarrierCoalescer.shouldSkip(cmd, srcStage, dstStage, srcAccess, dstAccess, imageCount, bufferCount)) {
               return true;
            }

            VK10.vkCmdPipelineBarrier(
               cmd,
               srcStage,
               dstStage,
               info.dependencyFlags(),
               memory,
               buffers,
               images
            );

            Trace.mark("vkCmdPipelineBarrier returned");

            if (barrierCount++ == 0L) {
               VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] sync2 barrier emulation active (vkCmdPipelineBarrier2KHR -> vkCmdPipelineBarrier)");
            }

            return true;
         }
      } catch (Throwable error) {
         VulkanExtensionEmulator.LOGGER.error("[Vulkan Extension Emulator] Barrier translation failed", error);
         return false;
      } finally {
         if (profiling) {
            FrameProfiler.addEmulation(start);
         }
      }
   }

   public static boolean writeTimestamp(VkCommandBuffer cmd, long stageMask, long queryPool, int query) {
      if (cmd == null) {
         return false;
      } else if (VulkanExtensionEmulator.config().disableTimestamps) {
         if (!warnedTimestampsDisabled) {
            warnedTimestampsDisabled = true;
            VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Timestamp queries skipped (driver reports timestampValidBits=0)");
         }

         return true;
      } else if (NativeCaps.sync2Timestamp) {
         KHRSynchronization2.vkCmdWriteTimestamp2KHR(cmd, stageMask, queryPool, query);
         return true;
      } else {
         if (VulkanExtensionEmulator.config().trace) {
            Trace.mark("vkCmdWriteTimestamp", "stage=0x" + Long.toHexString(stageMask));
         }

         try {
            checkHighBits(stageMask);
            int stage = (int) stageMask;

            if (stage == 0) {
               stage = 8192;
            } else {
               stage = Integer.highestOneBit(stage);
            }

            VK10.vkCmdWriteTimestamp(cmd, stage, queryPool, query);
            return true;
         } catch (Throwable error) {
            VulkanExtensionEmulator.LOGGER.error("[Vulkan Extension Emulator] Timestamp translation failed", error);
            return false;
         }
      }
   }

   private static void checkHighBits(long mask) {
      if ((mask & -4294967296L) != 0L && !warnedHighStageBits) {
         warnedHighStageBits = true;
         VulkanExtensionEmulator.LOGGER.warn("[Vulkan Extension Emulator] Barrier uses sync2-only stage bits above bit 31 (0x{}); these have no Vulkan 1.0 equivalent and were dropped.", Long.toHexString(mask & -4294967296L));
      }
   }

   public static long barriersTranslated() {
      return barrierCount;
   }
}