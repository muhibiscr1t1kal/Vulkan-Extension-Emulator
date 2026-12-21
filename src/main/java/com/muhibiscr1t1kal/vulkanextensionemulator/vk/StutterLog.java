package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import com.muhibiscr1t1kal.vulkanextensionemulator.VulkanExtensionEmulator;

public final class StutterLog {
   private static final long WINDOW_NS = 120000000000L;
   private static final long SLOW_FRAME_NS = 80000000L;
   private static final long THROTTLE_NS = 10000000000L;

   private static volatile long windowStart = Long.MAX_VALUE;
   private static volatile long lastReport;

   private StutterLog() {
   }

   public static void markWorldJoin() {
      if (VulkanExtensionEmulator.config().stutterLog) {
         windowStart = System.nanoTime();
         VulkanExtensionEmulator.LOGGER.info("[Vulkan Extension Emulator] Stutter telemetry armed (120s window after world join)");
      }
   }

   public static void noteFrame(long totalNs, long emuNs, long gpuWaitNs, long acquireNs) {
      if (VulkanExtensionEmulator.config().stutterLog) {
         long now = System.nanoTime();

         if (windowStart != Long.MAX_VALUE && now - windowStart <= WINDOW_NS && totalNs >= SLOW_FRAME_NS) {
            if (now - lastReport >= THROTTLE_NS) {
               lastReport = now;

               long other = Math.max(0L, totalNs - emuNs - gpuWaitNs - acquireNs);

               VulkanExtensionEmulator.LOGGER.warn(
                  "[Vulkan Extension Emulator] STUTTER {}ms = emu {}ms + gpuWait {}ms + acquire {}ms + other {}ms",
                  new Object[]{ms(totalNs), ms(emuNs), ms(gpuWaitNs), ms(acquireNs), ms(other)}
               );
            }
         }
      }
   }

   private static String ms(long ns) {
      return String.format("%.1f", new Object[]{(double)ns / 1000000.0});
   }
}