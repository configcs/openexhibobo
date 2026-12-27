package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityCrit2FX$MagicFactory implements IParticleFactory {
   public EntityFX getEntityFX(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      EntityCrit2FX var16 = new EntityCrit2FX(var2, var3, var5, var7, var9, var11, var13);
      ((EntityFX)var16).setRBGColorF(((EntityFX)var16).getRedColorF() * 0.3F, ((EntityFX)var16).getGreenColorF() * 0.8F, ((EntityFX)var16).getBlueColorF());
      ((EntityFX)var16).nextTextureIndexX();
      return var16;
   }
}
