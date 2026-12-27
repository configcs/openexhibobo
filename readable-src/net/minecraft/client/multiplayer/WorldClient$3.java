package net.minecraft.client.multiplayer;

import java.util.concurrent.Callable;

public class WorldClient$3 implements Callable {
   final WorldClient this$0;

   WorldClient$3(WorldClient var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.mc.thePlayer.getClientBrand();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
