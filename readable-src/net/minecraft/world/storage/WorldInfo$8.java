package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$8 implements Callable {
   final WorldInfo this$0;
   public static final String a = "Rain time: %d (now: %b), thunder time: %d (now: %b)";

   WorldInfo$8(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return String.format("Rain time: %d (now: %b), thunder time: %d (now: %b)", this.this$0.a, this.this$0.raining, this.this$0.p, this.this$0.thundering);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
