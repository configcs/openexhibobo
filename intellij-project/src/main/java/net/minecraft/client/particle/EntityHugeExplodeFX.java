package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityHugeExplodeFX extends EntityFX {
   public int timeSinceStart;
   public int maximumTime;
   public static final long cb = 2449388396863291400L;

   public EntityHugeExplodeFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      super(var1, var2, var4, var6, (double)0.0F, (double)0.0F, (double)0.0F);
      this.maximumTime = (int)cb;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
   }

   public void onUpdate() {
      for(int var2 = 0; var2 < 6; ++var2) {
         double var3 = this.posX + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4.0F;
         double var5 = this.posY + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4.0F;
         double var7 = this.posZ + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4.0F;
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, var3, var5, var7, (double)((float)this.timeSinceStart / (float)this.maximumTime), (double)0.0F, (double)0.0F, new int[0]);
      }

      ++this.timeSinceStart;
      if (this.timeSinceStart == this.maximumTime) {
         this.setDead();
      }

   }

   public int getFXLayer() {
      return 1;
   }
}
