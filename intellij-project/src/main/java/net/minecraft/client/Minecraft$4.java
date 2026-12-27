package net.minecraft.client;

import java.util.concurrent.Callable;

public class Minecraft$4 implements Callable {
   final Minecraft this$0;

   Minecraft$4(Minecraft var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.currentScreen.getClass().getCanonicalName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
