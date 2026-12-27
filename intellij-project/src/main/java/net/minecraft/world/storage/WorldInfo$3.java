package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$3 implements Callable {
   final WorldInfo this$0;

   WorldInfo$3(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.generatorOptions;
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
