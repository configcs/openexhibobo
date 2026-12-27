package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$5 implements Callable {
   final WorldInfo this$0;
   public static final String a = "%d game time, %d day time";

   WorldInfo$5(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return String.format("%d game time, %d day time", this.this$0.totalTime, this.this$0.worldTime);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
