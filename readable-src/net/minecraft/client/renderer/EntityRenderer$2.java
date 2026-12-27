package net.minecraft.client.renderer;

import java.util.concurrent.Callable;

public class EntityRenderer$2 implements Callable {
   final EntityRenderer this$0;

   EntityRenderer$2(EntityRenderer var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.mc.currentScreen.getClass().getCanonicalName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
