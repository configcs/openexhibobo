package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer$3 implements Callable {
   final MinecraftServer this$0;

   MinecraftServer$3(MinecraftServer var1) {
      this.this$0 = var1;
   }

   public String call() {
      int var10000 = this.this$0.serverConfigManager.getCurrentPlayerCount();
      return var10000 + " / " + this.this$0.serverConfigManager.getMaxPlayers() + "; " + String.valueOf(this.this$0.serverConfigManager.getPlayerList());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
