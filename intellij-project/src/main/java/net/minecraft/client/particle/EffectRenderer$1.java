package net.minecraft.client.particle;

import java.util.concurrent.Callable;

public class EffectRenderer$1 implements Callable {
   final EntityFX val$p_178923_1_;

   EffectRenderer$1(EffectRenderer var1, EntityFX var2) {
      this.val$p_178923_1_ = var2;
   }

   public String call() throws Exception {
      return this.val$p_178923_1_.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
