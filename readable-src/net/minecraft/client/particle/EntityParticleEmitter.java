package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityParticleEmitter extends EntityFX {
   public Entity attachedEntity;
   public int age;
   public int lifetime;
   public EnumParticleTypes particleTypes;
   public static final long cb = -1351183637441150973L;

   public EntityParticleEmitter(World var1, Entity var2, EnumParticleTypes var3) {
      super(var1, var2.posX, var2.getEntityBoundingBox().minY + (double)(var2.height / 2.0F), var2.posZ, var2.motionX, var2.motionY, var2.motionZ);
      this.attachedEntity = var2;
      this.lifetime = (int)cb;
      this.particleTypes = var3;
      this.onUpdate();
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
   }

   public void onUpdate() {
      for(int var2 = 0; var2 < 16; ++var2) {
         double var3 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         double var5 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         double var7 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         if (var3 * var3 + var5 * var5 + var7 * var7 <= (double)1.0F) {
            double var9 = this.attachedEntity.posX + var3 * (double)this.attachedEntity.width / (double)4.0F;
            double var11 = this.attachedEntity.getEntityBoundingBox().minY + (double)(this.attachedEntity.height / 2.0F) + var5 * (double)this.attachedEntity.height / (double)4.0F;
            double var13 = this.attachedEntity.posZ + var7 * (double)this.attachedEntity.width / (double)4.0F;
            this.worldObj.spawnParticle(this.particleTypes, false, var9, var11, var13, var3, var5 + 0.2, var7, new int[0]);
         }
      }

      ++this.age;
      if (this.age >= this.lifetime) {
         this.setDead();
      }

   }

   public int getFXLayer() {
      return 3;
   }
}
