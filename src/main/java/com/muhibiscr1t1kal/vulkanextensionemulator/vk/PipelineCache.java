package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import com.muhibiscr1t1kal.vulkanextensionemulator.VulkanExtensionEmulator;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPipelineCacheCreateInfo;
import net.neoforged.fml.loading.FMLPaths;

public final class PipelineCache {
   private static final int FORMAT_VERSION = 1;
   private static final String FILE_NAME = "vulkanextensionemulator-pipeline-cache.bin";
   private static VkDevice device;
   private static long handle = 0L;
   private static Path cachePath;
   private static int loadedBytes;
   private static byte[] currentUuid = new byte[24];

   private PipelineCache() {
   }

   public static boolean enabled() {
      if (VulkanExtensionEmulator.config().usePipelineCache) {
         return true;
      } else if (!VulkanExtensionEmulator.config().pipelineCacheAuto) {
         return false;
      } else if (VulkanExtensionEmulator.isEmulating()) {
         return false;
      } else {
         VulkanProbe.Result result = VulkanExtensionEmulator.probeResult();
         return result != null && (result.apiMajor() > 1 || result.apiMajor() == 1 && result.apiMinor() >= 2);
      }
   }

   public static long handle() {
      return handle;
   }

   public static void init(VkDevice vkDevice, long deviceUuidLow, long deviceUuidHigh, int driverVersion) {
      if (enabled() && handle == 0L) {
         device = vkDevice;
         byte[] seed = null;

         try {
            cachePath = FMLPaths.GAMEDIR.get().resolve("vulkanextensionemulator").resolve(FILE_NAME);
            seed = readSeed(cachePath, deviceUuidLow, deviceUuidHigh, driverVersion);
         } catch (Throwable throwable) {
            VulkanExtensionEmulator.LOGGER.warn("[Vulkan Extension Emulator] Could not read pipeline cache; starting empty", throwable);
         }

         try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPipelineCacheCreateInfo createInfo = VkPipelineCacheCreateInfo.calloc(stack).sType$Default();
            ByteBuffer initialData = null;

            try {
               if (seed != null && seed.length > 0) {
                  initialData = MemoryUtil.memAlloc(seed.length);
                  initialData.put(seed).flip();
                  createInfo.pInitialData(initialData);
                  loadedBytes = seed.length;
               }

               LongBuffer buffer = stack.callocLong(1);
               int result = VK10.vkCreatePipelineCache(device, createInfo, (VkAllocationCallbacks)null, buffer);

               if (result == 0) {
                  handle = buffer.get(0);

                  if (loadedBytes > 0) {
                     VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Pipeline cache primed from disk ({} KiB) — shader compiles should not stall the first frames", loadedBytes / 1024);
                  } else {
                     VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Pipeline cache created empty; it will be saved on exit and reused next launch");
                  }
               } else {
                  VulkanExtensionEmulator.LOGGER.warn("[Vulkan Extension Emulator] vkCreatePipelineCache failed ({}); pipelines will compile uncached", result);
                  handle = 0L;
               }
            } finally {
               if (initialData != null) {
                  MemoryUtil.memFree(initialData);
               }
            }
         } catch (Throwable throwable) {
            VulkanExtensionEmulator.LOGGER.warn("[Vulkan Extension Emulator] Pipeline cache unavailable", throwable);
            handle = 0L;
         }
      }
   }

   public static void shutdown() {
      if (handle != 0L && device != null) {
         try {
            VK10.vkDeviceWaitIdle(device);
         } catch (Throwable ignored) {
         }

         try {
            save();
         } catch (Throwable throwable) {
            VulkanExtensionEmulator.LOGGER.warn("[Vulkan Extension Emulator] Could not save pipeline cache", throwable);
         }

         VK10.vkDestroyPipelineCache(device, handle, (VkAllocationCallbacks)null);
         handle = 0L;
         device = null;
      }
   }

   private static void save() throws IOException {
      if (cachePath == null) {
         return;
      }

      try (MemoryStack stack = MemoryStack.stackPush()) {
         PointerBuffer sizeBuffer = stack.mallocPointer(1);

         if (VK10.vkGetPipelineCacheData(device, handle, sizeBuffer, (ByteBuffer)null) != 0) {
            return;
         }

         int size = (int)sizeBuffer.get(0);

         if (size <= 0) {
            return;
         }

         ByteBuffer data = MemoryUtil.memAlloc(size);

         try {
            sizeBuffer.put(0, (long)size);

            if (VK10.vkGetPipelineCacheData(device, handle, sizeBuffer, data) != 0) {
               return;
            }

            byte[] cacheData = new byte[size];
            data.get(cacheData);

            Files.createDirectories(cachePath.getParent());

            Path tempPath = cachePath.resolveSibling(FILE_NAME + ".tmp");

            try (OutputStream outputStream = Files.newOutputStream(tempPath, new OpenOption[0])) {
               outputStream.write(header());
               outputStream.write(cacheData);
            }

            Files.move(tempPath, cachePath, StandardCopyOption.REPLACE_EXISTING);

            VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Pipeline cache saved ({} KiB, was {} KiB at load)", size / 1024, loadedBytes / 1024);
         } finally {
            MemoryUtil.memFree(data);
         }
      }
   }

   private static byte[] header() {
      return currentUuid;
   }

   private static byte[] readSeed(Path path, long uuidLow, long uuidHigh, int driverVersion) throws IOException {
      ByteBuffer buffer = ByteBuffer.allocate(24);
      buffer.putInt(FORMAT_VERSION);
      buffer.putInt(driverVersion);
      buffer.putLong(uuidLow);
      buffer.putLong(uuidHigh);

      currentUuid = buffer.array();

      if (!Files.isReadable(path)) {
         return null;
      }

      byte[] data = Files.readAllBytes(path);

      if (data.length <= 24) {
         return null;
      }

      for (int i = 0; i < 24; ++i) {
         if (data[i] != currentUuid[i]) {
            VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Pipeline cache is from a different device or driver version; starting fresh");
            return null;
         }
      }

      byte[] seed = new byte[data.length - 24];
      System.arraycopy(data, 24, seed, 0, seed.length);
      return seed;
   }
}