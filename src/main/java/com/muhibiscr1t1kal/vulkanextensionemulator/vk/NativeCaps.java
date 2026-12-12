package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import org.lwjgl.vulkan.VkDevice;

public final class NativeCaps {
   private static boolean resolved;
   public static boolean sync2Barrier;
   public static boolean sync2Timestamp;
   public static boolean submit2;

   private NativeCaps() {
   }

   public static void resolve(VkDevice device) {
      if (!resolved && device != null) {
         resolved = true;
         sync2Barrier = device.getCapabilities().vkCmdPipelineBarrier2KHR != 0L;
         sync2Timestamp = device.getCapabilities().vkCmdWriteTimestamp2KHR != 0L;
         submit2 = device.getCapabilities().vkQueueSubmit2KHR != 0L;
      }
   }
}
