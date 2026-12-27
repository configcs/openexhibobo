package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public class EntityFootStepFX$Factory implements IParticleFactory {
   public EntityFX getEntityFX(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      return new EntityFootStepFX(Minecraft.getMinecraft().getTextureManager(), var2, var3, var5, var7);
   }
}
