package net.minecraft.client.particle;

import client.module.misc.Performance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFX extends Entity {
   public int particleTextureIndexX;
   public int particleTextureIndexY;
   public float Xl;
   public float Xg;
   public int particleAge;
   public int particleMaxAge;
   public float particleScale;
   public float particleGravity;
   public float particleRed;
   public float particleGreen;
   public float particleBlue;
   public float particleAlpha;
   public TextureAtlasSprite particleIcon;
   public static double interpPosX = (double)0.0F;
   public static double interpPosY = (double)0.0F;
   public static double interpPosZ = (double)0.0F;

   public EntityFX(World var1, double var2, double var4, double var6) {
      super(var1);
      this.particleAlpha = 1.0F;
      this.setSize(0.2F, 0.2F);
      this.setPosition(var2, var4, var6);
      this.lastTickPosX = this.prevPosX = var2;
      this.lastTickPosY = this.prevPosY = var4;
      this.lastTickPosZ = this.prevPosZ = var6;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.Xl = this.rand.nextFloat() * 3.0F;
      this.Xg = this.rand.nextFloat() * 3.0F;
      this.particleScale = (this.rand.nextFloat() * 0.5F + 0.5F) * 2.0F;
      this.particleMaxAge = (int)(4.0F / (this.rand.nextFloat() * 0.9F + 0.1F));
      this.particleAge = 0;
   }

   public EntityFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      this(var1, var2, var4, var6);
      this.motionX = var8 + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.4F;
      this.motionY = var10 + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.4F;
      this.motionZ = var12 + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.4F;
      float var14 = (float)(Math.random() + Math.random() + (double)1.0F) * 0.15F;
      float var15 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
      this.motionX = this.motionX / (double)var15 * (double)var14 * (double)0.4F;
      this.motionY = this.motionY / (double)var15 * (double)var14 * (double)0.4F + (double)0.1F;
      this.motionZ = this.motionZ / (double)var15 * (double)var14 * (double)0.4F;
   }

   public EntityFX multiplyVelocity(float var1) {
      this.motionX *= (double)var1;
      this.motionY = (this.motionY - (double)0.1F) * (double)var1 + (double)0.1F;
      this.motionZ *= (double)var1;
      return this;
   }

   public EntityFX multipleParticleScaleBy(float var1) {
      this.setSize(0.2F * var1, 0.2F * var1);
      this.particleScale *= var1;
      return this;
   }

   public void setRBGColorF(float var1, float var2, float var3) {
      this.particleRed = var1;
      this.particleGreen = var2;
      this.particleBlue = var3;
   }

   public void setAlphaF(float var1) {
      if (this.particleAlpha == 1.0F && var1 < 1.0F) {
         Minecraft.getMinecraft().effectRenderer.H(this);
      } else if (this.particleAlpha < 1.0F && var1 == 1.0F) {
         Minecraft.getMinecraft().effectRenderer.s(this);
      }

      this.particleAlpha = var1;
   }

   public float getRedColorF() {
      return this.particleRed;
   }

   public float getGreenColorF() {
      return this.particleGreen;
   }

   public float getBlueColorF() {
      return this.particleBlue;
   }

   public float getAlpha() {
      return this.particleAlpha;
   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void entityInit() {
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionY -= 0.04 * (double)this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.98F;
      this.motionY *= (double)0.98F;
      this.motionZ *= (double)0.98F;
      if (this.onGround) {
         this.motionX *= (double)0.7F;
         this.motionZ *= (double)0.7F;
      }

   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = (float)this.particleTextureIndexX / 16.0F;
      float var10 = var9 + 0.0624375F;
      float var11 = (float)this.particleTextureIndexY / 16.0F;
      float var12 = var11 + 0.0624375F;
      float var13 = 0.1F * this.particleScale;
      if (this.particleIcon != null) {
         var9 = this.particleIcon.getMinU();
         var10 = this.particleIcon.getMaxU();
         var11 = this.particleIcon.getMinV();
         var12 = this.particleIcon.getMaxV();
      }

      float var14 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)var3 - interpPosX);
      float var15 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)var3 - interpPosY);
      float var16 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)var3 - interpPosZ);
      int var17 = Performance.enabled && (Boolean)Performance.particlecolor.getValue() ? 15728880 : this.getBrightnessForRender(var3);
      int var18 = var17 >> 16 & '\uffff';
      int var19 = var17 & '\uffff';
      var1.pos((double)(var14 - var4 * var13 - var7 * var13), (double)(var15 - var5 * var13), (double)(var16 - var6 * var13 - var8 * var13)).tex((double)var10, (double)var12).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(var18, var19).w();
      var1.pos((double)(var14 - var4 * var13 + var7 * var13), (double)(var15 + var5 * var13), (double)(var16 - var6 * var13 + var8 * var13)).tex((double)var10, (double)var11).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(var18, var19).w();
      var1.pos((double)(var14 + var4 * var13 + var7 * var13), (double)(var15 + var5 * var13), (double)(var16 + var6 * var13 + var8 * var13)).tex((double)var9, (double)var11).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(var18, var19).w();
      var1.pos((double)(var14 + var4 * var13 - var7 * var13), (double)(var15 - var5 * var13), (double)(var16 + var6 * var13 - var8 * var13)).tex((double)var9, (double)var12).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(var18, var19).w();
   }

   public int getFXLayer() {
      return 0;
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
   }

   public void setParticleIcon(TextureAtlasSprite var1) {
      int var3 = this.getFXLayer();
      if (var3 == 1) {
         this.particleIcon = var1;
      } else {
         throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
      }
   }

   public void setParticleTextureIndex(int var1) {
      if (this.getFXLayer() != 0) {
         throw new RuntimeException("Invalid call to Particle.setMiscTex");
      } else {
         this.particleTextureIndexX = var1 % 16;
         this.particleTextureIndexY = var1 / 16;
      }
   }

   public void nextTextureIndexX() {
      ++this.particleTextureIndexX;
   }

   public boolean canAttackWithItem() {
      return false;
   }

   public String toString() {
      String var10000 = this.getClass().getSimpleName();
      int var1 = this.particleAge;
      float var2 = this.particleAlpha;
      float var3 = this.particleBlue;
      float var4 = this.particleGreen;
      float var5 = this.particleRed;
      double var6 = this.posZ;
      double var8 = this.posY;
      double var10 = this.posX;
      return var10000 + ", Pos (" + var10 + "," + var8 + "," + var6 + "), RGBA (" + var5 + "," + var4 + "," + var3 + "," + var2 + "), Age " + var1;
   }
}
