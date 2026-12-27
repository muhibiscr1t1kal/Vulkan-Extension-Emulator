package com.muhibiscr1t1kal.vulkanextensionemulator.api;

import java.util.concurrent.CopyOnWriteArrayList;

public final class VEENativeTickEventsAPI {
   public static final Event END_CLIENT_TICK = new Event();

   public static void fireEndClientTick(Object var0) {
      Object[] var1 = END_CLIENT_TICK.snapshot();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         Object var4 = var1[var3];

         try {
            ((EndTick)var4).onEndTick(var0);
         } catch (Throwable var6) {
            System.err.println("[Vulkan Extension Emulator] END_CLIENT_TICK listener failed: " + String.valueOf(var6));
         }
      }

   }

   private VEENativeTickEventsAPI() {
   }

   public static final class Event {
      private final CopyOnWriteArrayList listeners = new CopyOnWriteArrayList();

      public void register(Object var1) {
         if (var1 != null) {
            this.listeners.addIfAbsent(var1);
         }

      }

      private Object[] snapshot() {
         return this.listeners.toArray();
      }
   }

   @FunctionalInterface
   public interface EndTick {
      void onEndTick(Object var1);
   }
}