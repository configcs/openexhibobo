package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$1 implements Callable {
   final WorldInfo this$0;

   WorldInfo$1(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return String.valueOf(this.this$0.getSeed());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
