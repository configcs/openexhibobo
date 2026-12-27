package net.minecraft.client.multiplayer;

import java.util.concurrent.Callable;

public class WorldClient$2 implements Callable {
   final WorldClient this$0;
   public static final String a = " total; ";

   WorldClient$2(WorldClient var1) {
      this.this$0 = var1;
   }

   public String call() {
      int var10000 = this.this$0.entitySpawnQueue.size();
      return var10000 + " total; " + String.valueOf(this.this$0.entitySpawnQueue);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
