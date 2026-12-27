package net.minecraft.entity;

import java.util.concurrent.Callable;

public class EntityTracker$1 implements Callable {
   final int val$updateFrequency;
   public static final long b = -6584215386953089025L;

   EntityTracker$1(EntityTracker var1, int var2) {
      this.val$updateFrequency = var2;
   }

   public String call() throws Exception {
      String var1 = "Once per " + this.val$updateFrequency + " ticks";
      if (this.val$updateFrequency == (int)b) {
         var1 = "Maximum (" + var1 + ")";
      }

      return var1;
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
