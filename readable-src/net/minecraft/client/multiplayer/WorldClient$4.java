package net.minecraft.client.multiplayer;

import java.util.concurrent.Callable;

public class WorldClient$4 implements Callable {
   final WorldClient this$0;

   WorldClient$4(WorldClient var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.mc.getIntegratedServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
