package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityFirework$SparkFX extends EntityFX {
   public int baseTextureIndex = 160;
   public boolean A2;
   public boolean twinkle;
   public final EffectRenderer AD;
   public float fadeColourRed;
   public float fadeColourGreen;
   public float fadeColourBlue;
   public boolean hasFadeColour;

   public EntityFirework$SparkFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12, EffectRenderer var14) {
      super(var1, var2, var4, var6);
      this.motionX = var8;
      this.motionY = var10;
      this.motionZ = var12;
      this.AD = var14;
      this.particleScale *= 0.75F;
      this.particleMaxAge = 48 + this.rand.nextInt(12);
      this.noClip = false;
   }

   public void e(boolean var1) {
      this.A2 = var1;
   }

   public void setTwinkle(boolean var1) {
      this.twinkle = var1;
   }

   public void setColour(int var1) {
      float var2 = (float)((var1 & 16711680) >> 16) / 255.0F;
      float var3 = (float)((var1 & '\uff00') >> 8) / 255.0F;
      float var4 = (float)((var1 & 255) >> 0) / 255.0F;
      float var5 = 1.0F;
      this.setRBGColorF(var2 * var5, var3 * var5, var4 * var5);
   }

   public void setFadeColour(int var1) {
      this.fadeColourRed = (float)((var1 & 16711680) >> 16) / 255.0F;
      this.fadeColourGreen = (float)((var1 & '\uff00') >> 8) / 255.0F;
      this.fadeColourBlue = (float)((var1 & 255) >> 0) / 255.0F;
      this.hasFadeColour = true;
   }

   public AxisAlignedBB getCollisionBoundingBox() {
      return null;
   }

   public boolean canBePushed() {
      return false;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (!this.twinkle || this.particleAge < this.particleMaxAge / 3 || (this.particleAge + this.particleMaxAge) / 3 % 2 == 0) {
         super.renderParticle(var1, var2, var3, var4, var5, var6, var7, var8);
      }

   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      if (this.particleAge > this.particleMaxAge / 2) {
         this.setAlphaF(1.0F - ((float)this.particleAge - (float)(this.particleMaxAge / 2)) / (float)this.particleMaxAge);
         if (this.hasFadeColour) {
            this.particleRed += (this.fadeColourRed - this.particleRed) * 0.2F;
            this.particleGreen += (this.fadeColourGreen - this.particleGreen) * 0.2F;
            this.particleBlue += (this.fadeColourBlue - this.particleBlue) * 0.2F;
         }
      }

      this.setParticleTextureIndex(this.baseTextureIndex + (7 - this.particleAge * 8 / this.particleMaxAge));
      this.motionY -= 0.004;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.91F;
      this.motionY *= (double)0.91F;
      this.motionZ *= (double)0.91F;
      if (this.onGround) {
         this.motionX *= (double)0.7F;
         this.motionZ *= (double)0.7F;
      }

      if (this.A2 && this.particleAge < this.particleMaxAge / 2 && (this.particleAge + this.particleMaxAge) % 2 == 0) {
         EntityFirework$SparkFX var1 = new EntityFirework$SparkFX(this.worldObj, this.posX, this.posY, this.posZ, (double)0.0F, (double)0.0F, (double)0.0F, this.AD);
         var1.setAlphaF(0.99F);
         var1.setRBGColorF(this.particleRed, this.particleGreen, this.particleBlue);
         var1.particleAge = var1.particleMaxAge / 2;
         if (this.hasFadeColour) {
            var1.hasFadeColour = true;
            var1.fadeColourRed = this.fadeColourRed;
            var1.fadeColourGreen = this.fadeColourGreen;
            var1.fadeColourBlue = this.fadeColourBlue;
         }

         var1.twinkle = this.twinkle;
         this.AD.addEffect(var1);
      }

   }

   public int getBrightnessForRender(float var1) {
      return 15728880;
   }

   public float getBrightness(float var1) {
      return 1.0F;
   }
}
