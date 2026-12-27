package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntitySplashFX extends EntityRainFX {
   public EntitySplashFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      super(var1, var2, var4, var6);
      this.particleGravity = 0.04F;
      this.nextTextureIndexX();
      if (var10 == (double)0.0F && (var8 != (double)0.0F || var12 != (double)0.0F)) {
         this.motionX = var8;
         this.motionY = var10 + 0.1;
         this.motionZ = var12;
      }

   }
}
