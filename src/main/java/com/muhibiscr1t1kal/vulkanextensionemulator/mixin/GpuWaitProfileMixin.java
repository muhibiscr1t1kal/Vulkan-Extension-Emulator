package com.muhibiscr1t1kal.vulkanextensionemulator.mixin;

import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import com.muhibiscr1t1kal.vulkanextensionemulator.vk.FrameProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({VulkanCommandEncoder.class})
public abstract class GpuWaitProfileMixin {
   private long vulkanextensionemulator$waitStart;

   @Inject(
      method = {"awaitSubmitCompletion"},
      at = {@At("HEAD")},
      require = 0
   )
   private void vulkanextensionemulator$beginWait(long submitIndex, long timeout, CallbackInfoReturnable cir) {
      this.vulkanextensionemulator$waitStart = FrameProfiler.enabled() ? System.nanoTime() : 0L;
   }

   @Inject(
      method = {"awaitSubmitCompletion"},
      at = {@At("RETURN")},
      require = 0
   )
   private void vulkanextensionemulator$endWait(long submitIndex, long timeout, CallbackInfoReturnable cir) {
      if (this.vulkanextensionemulator$waitStart != 0L) {
         FrameProfiler.addGpuWait(this.vulkanextensionemulator$waitStart);
      }
   }
}