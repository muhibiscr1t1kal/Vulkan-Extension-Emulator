package com.muhibiscr1t1kal.vulkanextensionemulator.vk;

import com.muhibiscr1t1kal.vulkanextensionemulator.VulkanExtensionEmulator;

public final class FrameProfiler {
   private static long frameStart;
   private static long emulationNs;
   private static long gpuWaitNs;
   private static long acquireNs;
   private static int reports;
   private static long slowFrames;
   private static long totalFrames;
   private static long sumEmulation;
   private static long sumGpuWait;
   private static long sumAcquire;
   private static long sumFrame;

   private FrameProfiler() {
   }

   public static boolean enabled() {
      return VulkanExtensionEmulator.config().profileFrames
         || VulkanExtensionEmulator.config().stutterLog;
   }

   public static void beginFrame() {
      boolean profiling = enabled();
      boolean adaptiveDepth = VulkanExtensionEmulator.config().adaptiveDepth;

      frameStart = profiling || adaptiveDepth ? System.nanoTime() : 0L;

      if (profiling) {
         emulationNs = 0L;
         gpuWaitNs = 0L;
         acquireNs = 0L;
      }
   }

   public static void addEmulation(long startNs) {
      if (enabled()) {
         emulationNs += System.nanoTime() - startNs;
      }
   }

   public static void addGpuWait(long startNs) {
      if (enabled()) {
         gpuWaitNs += System.nanoTime() - startNs;
      }
   }

   public static void addAcquire(long startNs) {
      if (enabled()) {
         acquireNs += System.nanoTime() - startNs;
      }
   }

   public static void endFrame() {
      if (frameStart != 0L) {
         long elapsed = System.nanoTime() - frameStart;
         frameStart = 0L;

         if (VulkanExtensionEmulator.config().adaptiveDepth) {
            PipelineDepth.noteFrameTime(elapsed);
         }

         if (enabled()) {
            ++totalFrames;
            sumFrame += elapsed;
            sumEmulation += emulationNs;
            sumGpuWait += gpuWaitNs;
            sumAcquire += acquireNs;

            if (elapsed >= 33000000L) {
               ++slowFrames;

               if (reports < 40) {
                  ++reports;
                  long other = Math.max(0L, elapsed - emulationNs - gpuWaitNs - acquireNs);

                  VulkanExtensionEmulator.LOGGER.info(
                     "[Vulkan Extension Emulator] SLOW FRAME {}ms = emulation {}ms + gpuWait {}ms + acquire {}ms + other {}ms",
                     new Object[]{ms(elapsed), ms(emulationNs), ms(gpuWaitNs), ms(acquireNs), ms(other)}
                  );

                  if (reports == 40) {
                     VulkanExtensionEmulator.LOGGER.info(
                        "[Vulkan Extension Emulator] (further slow frames counted but not logged)"
                     );
                  }
               }
            }

            if (VulkanExtensionEmulator.config().stutterLog) {
               StutterLog.noteFrame(elapsed, emulationNs, gpuWaitNs, acquireNs);
            }
         }
      }
   }

   public static String summary() {
      return enabled() && totalFrames != 0L
         ? String.format(
            "frame profile: %d frames, %d slow (%.1f%%) | avg %.1fms = emu %.2fms + gpuWait %.2fms + acquire %.2fms + other %.2fms",
            new Object[]{
               totalFrames,
               slowFrames,
               100.0 * (double)slowFrames / (double)totalFrames,
               (double)sumFrame / 1000000.0 / (double)totalFrames,
               (double)sumEmulation / 1000000.0 / (double)totalFrames,
               (double)sumGpuWait / 1000000.0 / (double)totalFrames,
               (double)sumAcquire / 1000000.0 / (double)totalFrames,
               (double)Math.max(0L, sumFrame - sumEmulation - sumGpuWait - sumAcquire) / 1000000.0 / (double)totalFrames
            }
         )
         : "frame profile: disabled";
   }

   private static String ms(long ns) {
      return String.format("%.1f", new Object[]{(double)ns / 1000000.0});
   }
}