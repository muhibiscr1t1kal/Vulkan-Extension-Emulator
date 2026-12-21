package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import com.muhibiscr1t1kal.vulkanextensionemulator.VulkanExtensionEmulator;

public final class Metrics {
   private static long lastReport;
   private static long frames;
   private static long prevBarriersIssued;
   private static long prevBarriersCoalesced;
   private static long prevUnrolledDraws;

   private Metrics() {
   }

   public static void frame() {
      if (!VulkanExtensionEmulator.config().metrics) {
         return;
      }

      ++frames;
      long i = System.nanoTime();

      if (lastReport == 0L) {
         lastReport = i;
      } else if (i - lastReport >= 30000000000L) {
         report(i - lastReport);
         lastReport = i;
         frames = 0L;
      }
   }

   private static void report(long elapsedNs) {
      if (frames != 0L) {
         double d0 = (double)elapsedNs / 1.0E9;
         long i1 = BarrierCoalescer.issuedCount();
         long j1 = BarrierCoalescer.coalescedCount();
         long k1 = MultiDrawEmulation.unrolledDrawCount();
         long l2 = i1 - prevBarriersIssued;
         long i3 = j1 - prevBarriersCoalesced;
         long j3 = k1 - prevUnrolledDraws;
         double d2 = l2 > 0L ? Math.min(100.0, 100.0 * (double)i3 / (double)(l2 + i3)) : 0.0;

         VulkanExtensionEmulator.LOGGER.info(
            "[Vulkan Extension Emulator] {} fps | barrier {}/frame ({}% coalesced) | unrolled {}/frame",
            new Object[]{
               String.format("%.1f", new Object[]{(double)frames / d0}),
               per(l2),
               String.format("%.0f", new Object[]{d2}),
               per(j3)
            }
         );

         VulkanExtensionEmulator.LOGGER.info(
            "[Vulkan Extension Emulator] {}",
            FrameProfiler.summary()
         );

         prevBarriersIssued = i1;
         prevBarriersCoalesced = j1;
         prevUnrolledDraws = k1;
      }
   }

   private static String per(long total) {
      return frames == 0L ? "0" : String.valueOf(total / frames);
   }
}