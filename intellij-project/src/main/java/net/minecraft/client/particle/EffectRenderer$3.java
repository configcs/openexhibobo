package net.minecraft.client.particle;

import java.util.concurrent.Callable;

public class EffectRenderer$3 implements Callable {
   final EntityFX val$entityfx;

   EffectRenderer$3(EffectRenderer var1, EntityFX var2) {
      this.val$entityfx = var2;
   }

   public String call() throws Exception {
      return this.val$entityfx.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
