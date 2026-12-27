package net.minecraft.util;

import net.minecraft.client.Minecraft;

public class Timer {
   float ticksPerSecond;
   public double lastHRTime;
   public int elapsedTicks;
   public float renderPartialTicks;
   public float timerSpeed = 1.0F;
   public float elapsedPartialTicks;
   public long lastSyncSysClock;
   public long lastSyncHRClock;
   public long counter;
   public double timeSyncAdjustment = (double)1.0F;
   public static final long a = 8079351997997776906L;

   public Timer(float var1) {
      this.ticksPerSecond = var1;
      this.lastSyncSysClock = Minecraft.getSystemTime();
      this.lastSyncHRClock = System.nanoTime() / 1000000L;
   }

   public void updateTimer() {
      long var2 = Minecraft.getSystemTime();
      long var4 = var2 - this.lastSyncSysClock;
      long var6 = System.nanoTime() / 1000000L;
      double var8 = (double)var6 / (double)1000.0F;
      if (var4 <= 1000L && var4 >= 0L) {
         this.counter += var4;
         if (this.counter > 1000L) {
            long var10 = var6 - this.lastSyncHRClock;
            double var12 = (double)this.counter / (double)var10;
            this.timeSyncAdjustment += (var12 - this.timeSyncAdjustment) * (double)0.2F;
            this.lastSyncHRClock = var6;
            this.counter = 0L;
         }

         if (this.counter < 0L) {
            this.lastSyncHRClock = var6;
         }
      } else {
         this.lastHRTime = var8;
      }

      this.lastSyncSysClock = var2;
      double var14 = (var8 - this.lastHRTime) * this.timeSyncAdjustment;
      this.lastHRTime = var8;
      var14 = MathHelper.clampDouble(var14, (double)0.0F, (double)1.0F);
      this.elapsedPartialTicks = (float)((double)this.elapsedPartialTicks + var14 * (double)this.timerSpeed * (double)this.ticksPerSecond);
      this.elapsedTicks = (int)this.elapsedPartialTicks;
      this.elapsedPartialTicks -= (float)this.elapsedTicks;
      if (this.elapsedTicks > 10) {
         this.elapsedTicks = (int)a;
      }

      this.renderPartialTicks = this.elapsedPartialTicks;
   }
}
