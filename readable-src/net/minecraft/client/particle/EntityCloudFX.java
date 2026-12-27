package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityCloudFX extends EntityFX {
   float Gx;

   public EntityCloudFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      super(var1, var2, var4, var6, (double)0.0F, (double)0.0F, (double)0.0F);
      float var14 = 2.5F;
      this.motionX *= (double)0.1F;
      this.motionY *= (double)0.1F;
      this.motionZ *= (double)0.1F;
      this.motionX += var8;
      this.motionY += var10;
      this.motionZ += var12;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F - (float)(Math.random() * (double)0.3F);
      this.particleScale *= 0.75F;
      this.particleScale *= var14;
      this.Gx = this.particleScale;
      this.particleMaxAge = (int)((double)8.0F / (Math.random() * 0.8 + 0.3));
      this.particleMaxAge = (int)((float)this.particleMaxAge * var14);
      this.noClip = false;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = ((float)this.particleAge + var3) / (float)this.particleMaxAge * 32.0F;
      var9 = MathHelper.clamp_float(var9, 0.0F, 1.0F);
      this.particleScale = this.Gx * var9;
      super.renderParticle(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.96F;
      this.motionY *= (double)0.96F;
      this.motionZ *= (double)0.96F;
      EntityPlayer var1 = this.worldObj.getClosestPlayerToEntity(this, (double)2.0F);
      if (var1 != null && this.posY > var1.getEntityBoundingBox().minY) {
         this.posY += (var1.getEntityBoundingBox().minY - this.posY) * 0.2;
         this.motionY += (var1.motionY - this.motionY) * 0.2;
         this.setPosition(this.posX, this.posY, this.posZ);
      }

      if (this.onGround) {
         this.motionX *= (double)0.7F;
         this.motionZ *= (double)0.7F;
      }

   }
}
