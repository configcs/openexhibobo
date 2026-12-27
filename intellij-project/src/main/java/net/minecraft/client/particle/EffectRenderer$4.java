package net.minecraft.client.particle;

import java.util.concurrent.Callable;

public class EffectRenderer$4 implements Callable {
   final int val$i_f;

   EffectRenderer$4(EffectRenderer var1, int var2) {
      this.val$i_f = var2;
   }

   public String call() throws Exception {
      return this.val$i_f == 0 ? "MISC_TEXTURE" : (this.val$i_f == 1 ? "TERRAIN_TEXTURE" : (this.val$i_f == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.val$i_f));
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
