package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemDye;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFirework$StarterFX extends EntityFX {
   public int fireworkAge;
   public final EffectRenderer theEffectRenderer;
   public NBTTagList fireworkExplosions;
   boolean twinkle;

   public EntityFirework$StarterFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12, EffectRenderer var14, NBTTagCompound var15) {
      super(var1, var2, var4, var6, (double)0.0F, (double)0.0F, (double)0.0F);
      this.motionX = var8;
      this.motionY = var10;
      this.motionZ = var12;
      this.theEffectRenderer = var14;
      this.particleMaxAge = 8;
      if (var15 != null) {
         this.fireworkExplosions = var15.getTagList("Explosions", 10);
         if (this.fireworkExplosions.tagCount() == 0) {
            this.fireworkExplosions = null;
         } else {
            this.particleMaxAge = this.fireworkExplosions.tagCount() * 2 - 1;

            for(int var17 = 0; var17 < this.fireworkExplosions.tagCount(); ++var17) {
               NBTTagCompound var18 = this.fireworkExplosions.getCompoundTagAt(var17);
               if (var18.getBoolean("Flicker")) {
                  this.twinkle = true;
                  this.particleMaxAge += 15;
                  break;
               }
            }
         }
      }

   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
   }

   public void onUpdate() {
      if (this.fireworkAge == 0 && this.fireworkExplosions != null) {
         boolean var2 = this.f();
         boolean var3 = false;
         if (this.fireworkExplosions.tagCount() >= 3) {
            var3 = true;
         } else {
            for(int var4 = 0; var4 < this.fireworkExplosions.tagCount(); ++var4) {
               NBTTagCompound var5 = this.fireworkExplosions.getCompoundTagAt(var4);
               if (var5.getByte("Type") == 1) {
                  var3 = true;
                  break;
               }
            }
         }

         String var10000 = var3 ? "largeBlast" : "blast";
         String var14 = var2 ? "_far" : "";
         String var15 = var10000;
         String var20 = "fireworks." + var15 + var14;
         this.worldObj.playSound(this.posX, this.posY, this.posZ, var20, 20.0F, 0.95F + this.rand.nextFloat() * 0.1F, true);
      }

      if (this.fireworkAge % 2 == 0 && this.fireworkExplosions != null && this.fireworkAge / 2 < this.fireworkExplosions.tagCount()) {
         int var16 = this.fireworkAge / 2;
         NBTTagCompound var18 = this.fireworkExplosions.getCompoundTagAt(var16);
         byte var21 = var18.getByte("Type");
         boolean var22 = var18.getBoolean("Trail");
         boolean var6 = var18.getBoolean("Flicker");
         int[] var7 = var18.getIntArray("Colors");
         int[] var8 = var18.getIntArray("FadeColors");
         if (var7.length == 0) {
            var7 = new int[]{ItemDye.dyeColors[0]};
         }

         if (var21 == 1) {
            this.createBall((double)0.5F, 4, var7, var8, var22, var6);
         } else if (var21 == 2) {
            this.createShaped((double)0.5F, new double[][]{{(double)0.0F, (double)1.0F}, {0.3455, 0.309}, {0.9511, 0.309}, {0.3795918367346939, -0.12653061224489795}, {0.6122448979591837, -0.8040816326530612}, {(double)0.0F, -0.35918367346938773}}, var7, var8, var22, var6, false);
         } else if (var21 == 3) {
            this.createShaped((double)0.5F, new double[][]{{(double)0.0F, 0.2}, {0.2, 0.2}, {0.2, 0.6}, {0.6, 0.6}, {0.6, 0.2}, {0.2, 0.2}, {0.2, (double)0.0F}, {0.4, (double)0.0F}, {0.4, -0.6}, {0.2, -0.6}, {0.2, -0.4}, {(double)0.0F, -0.4}}, var7, var8, var22, var6, true);
         } else if (var21 == 4) {
            this.createBurst(var7, var8, var22, var6);
         } else {
            this.createBall((double)0.25F, 2, var7, var8, var22, var6);
         }

         int var9 = var7[0];
         float var10 = (float)((var9 & 16711680) >> 16) / 255.0F;
         float var11 = (float)((var9 & '\uff00') >> 8) / 255.0F;
         float var12 = (float)((var9 & 255) >> 0) / 255.0F;
         EntityFirework$OverlayFX var13 = new EntityFirework$OverlayFX(this.worldObj, this.posX, this.posY, this.posZ);
         var13.setRBGColorF(var10, var11, var12);
         this.theEffectRenderer.addEffect(var13);
      }

      ++this.fireworkAge;
      if (this.fireworkAge > this.particleMaxAge) {
         if (this.twinkle) {
            boolean var17 = this.f();
            String var19 = "fireworks." + (var17 ? "twinkle_far" : "twinkle");
            this.worldObj.playSound(this.posX, this.posY, this.posZ, var19, 20.0F, 0.9F + this.rand.nextFloat() * 0.15F, true);
         }

         this.setDead();
      }

   }

   public boolean f() {
      Minecraft var1 = Minecraft.getMinecraft();
      return var1 == null || var1.getRenderViewEntity() == null || var1.getRenderViewEntity().getDistanceSq(this.posX, this.posY, this.posZ) >= (double)256.0F;
   }

   public void createParticle(double var1, double var3, double var5, double var7, double var9, double var11, int[] var13, int[] var14, boolean var15, boolean var16) {
      EntityFirework$SparkFX var17 = new EntityFirework$SparkFX(this.worldObj, var1, var3, var5, var7, var9, var11, this.theEffectRenderer);
      var17.setAlphaF(0.99F);
      var17.e(var15);
      var17.setTwinkle(var16);
      int var18 = this.rand.nextInt(var13.length);
      var17.setColour(var13[var18]);
      if (var14 != null && var14.length > 0) {
         var17.setFadeColour(var14[this.rand.nextInt(var14.length)]);
      }

      this.theEffectRenderer.addEffect(var17);
   }

   public void createBall(double var1, int var3, int[] var4, int[] var5, boolean var6, boolean var7) {
      double var9 = this.posX;
      double var11 = this.posY;
      double var13 = this.posZ;

      for(int var15 = -var3; var15 <= var3; ++var15) {
         for(int var16 = -var3; var16 <= var3; ++var16) {
            for(int var17 = -var3; var17 <= var3; ++var17) {
               double var18 = (double)var16 + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)0.5F;
               double var20 = (double)var15 + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)0.5F;
               double var22 = (double)var17 + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)0.5F;
               double var24 = (double)MathHelper.sqrt_double(var18 * var18 + var20 * var20 + var22 * var22) / var1 + this.rand.nextGaussian() * 0.05;
               this.createParticle(var9, var11, var13, var18 / var24, var20 / var24, var22 / var24, var4, var5, var6, var7);
               if (var15 != -var3 && var15 != var3 && var16 != -var3 && var16 != var3) {
                  var17 += var3 * 2 - 1;
               }
            }
         }
      }

   }

   public void createShaped(double var1, double[][] var3, int[] var4, int[] var5, boolean var6, boolean var7, boolean var8) {
      double var10 = var3[0][0];
      double var12 = var3[0][1];
      this.createParticle(this.posX, this.posY, this.posZ, var10 * var1, var12 * var1, (double)0.0F, var4, var5, var6, var7);
      float var14 = this.rand.nextFloat() * (float)Math.PI;
      double var15 = var8 ? 0.034 : 0.34;

      for(int var17 = 0; var17 < 3; ++var17) {
         double var18 = (double)var14 + (double)((float)var17 * (float)Math.PI) * var15;
         double var20 = var10;
         double var22 = var12;

         for(int var24 = 1; var24 < var3.length; ++var24) {
            double var25 = var3[var24][0];
            double var27 = var3[var24][1];

            for(double var29 = (double)0.25F; var29 <= (double)1.0F; var29 += (double)0.25F) {
               double var31 = (var20 + (var25 - var20) * var29) * var1;
               double var33 = (var22 + (var27 - var22) * var29) * var1;
               double var35 = var31 * Math.sin(var18);
               var31 *= Math.cos(var18);

               for(double var37 = (double)-1.0F; var37 <= (double)1.0F; var37 += (double)2.0F) {
                  this.createParticle(this.posX, this.posY, this.posZ, var31 * var37, var33, var35 * var37, var4, var5, var6, var7);
               }
            }

            var20 = var25;
            var22 = var27;
         }
      }

   }

   public void createBurst(int[] var1, int[] var2, boolean var3, boolean var4) {
      double var6 = this.rand.nextGaussian() * 0.05;
      double var8 = this.rand.nextGaussian() * 0.05;

      for(int var10 = 0; var10 < 70; ++var10) {
         double var11 = this.motionX * (double)0.5F + this.rand.nextGaussian() * 0.15 + var6;
         double var13 = this.motionZ * (double)0.5F + this.rand.nextGaussian() * 0.15 + var8;
         double var15 = this.motionY * (double)0.5F + this.rand.nextDouble() * (double)0.5F;
         this.createParticle(this.posX, this.posY, this.posZ, var11, var15, var13, var1, var2, var3, var4);
      }

   }

   public int getFXLayer() {
      return 0;
   }
}
