package net.minecraft.client;

import java.util.concurrent.Callable;

public class Minecraft$9 implements Callable {
   final Minecraft this$0;

   Minecraft$9(Minecraft var1) {
      this.this$0 = var1;
   }

   public String call() {
      return this.this$0.gameSettings.useVbo ? "Yes" : "No";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
