package net.minecraft.client.particle;

import java.util.concurrent.Callable;

public class EffectRenderer$2 implements Callable {
   final int val$i;

   EffectRenderer$2(EffectRenderer var1, int var2) {
      this.val$i = var2;
   }

   public String call() throws Exception {
      return this.val$i == 0 ? "MISC_TEXTURE" : (this.val$i == 1 ? "TERRAIN_TEXTURE" : (this.val$i == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.val$i));
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
