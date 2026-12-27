package net.minecraft.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModelGuardian extends ModelBase {
   public ModelRenderer guardianBody;
   public ModelRenderer guardianEye;
   public ModelRenderer[] U;
   public ModelRenderer[] o;

   public ModelGuardian() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.U = new ModelRenderer[12];
      this.guardianBody = new ModelRenderer(this);
      this.guardianBody.setTextureOffset(0, 0).addBox(-6.0F, 10.0F, -8.0F, 12, 12, 16);
      this.guardianBody.setTextureOffset(0, 28).addBox(-8.0F, 10.0F, -6.0F, 2, 12, 12);
      this.guardianBody.setTextureOffset(0, 28).addBox(6.0F, 10.0F, -6.0F, 2, 12, 12, true);
      this.guardianBody.setTextureOffset(16, 40).addBox(-6.0F, 8.0F, -6.0F, 12, 2, 12);
      this.guardianBody.setTextureOffset(16, 40).addBox(-6.0F, 22.0F, -6.0F, 12, 2, 12);

      for(int var2 = 0; var2 < this.U.length; ++var2) {
         this.U[var2] = new ModelRenderer(this, 0, 0);
         this.U[var2].addBox(-1.0F, -4.5F, -1.0F, 2, 9, 2);
         this.guardianBody.addChild(this.U[var2]);
      }

      this.guardianEye = new ModelRenderer(this, 8, 0);
      this.guardianEye.addBox(-1.0F, 15.0F, 0.0F, 2, 2, 1);
      this.guardianBody.addChild(this.guardianEye);
      this.o = new ModelRenderer[3];
      this.o[0] = new ModelRenderer(this, 40, 0);
      this.o[0].addBox(-2.0F, 14.0F, 7.0F, 4, 4, 8);
      this.o[1] = new ModelRenderer(this, 0, 54);
      this.o[1].addBox(0.0F, 14.0F, 0.0F, 3, 3, 7);
      this.o[2] = new ModelRenderer(this);
      this.o[2].setTextureOffset(41, 32).addBox(0.0F, 14.0F, 0.0F, 2, 2, 6);
      this.o[2].setTextureOffset(25, 19).addBox(1.0F, 10.5F, 3.0F, 1, 9, 9);
      this.guardianBody.addChild(this.o[0]);
      this.o[0].addChild(this.o[1]);
      this.o[1].addChild(this.o[2]);
   }

   public int w() {
      return 54;
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.guardianBody.Y(var7);
   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      EntityGuardian var9 = (EntityGuardian)var7;
      float var10 = var3 - (float)var9.ticksExisted;
      this.guardianBody.rotateAngleY = var4 / (180F / (float)Math.PI);
      this.guardianBody.rotateAngleX = var5 / (180F / (float)Math.PI);
      float[] var11 = new float[]{1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F};
      float[] var12 = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F};
      float[] var13 = new float[]{0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F};
      float[] var14 = new float[]{0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F};
      float[] var15 = new float[]{-8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F};
      float[] var16 = new float[]{8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F};
      float var17 = (1.0F - var9.v(var10)) * 0.55F;

      for(int var18 = 0; var18 < 12; ++var18) {
         this.U[var18].rotateAngleX = (float)Math.PI * var11[var18];
         this.U[var18].rotateAngleY = (float)Math.PI * var12[var18];
         this.U[var18].rotateAngleZ = (float)Math.PI * var13[var18];
         this.U[var18].rotationPointX = var14[var18] * (1.0F + MathHelper.cos(var3 * 1.5F + (float)var18) * 0.01F - var17);
         this.U[var18].rotationPointY = 16.0F + var15[var18] * (1.0F + MathHelper.cos(var3 * 1.5F + (float)var18) * 0.01F - var17);
         this.U[var18].rotationPointZ = var16[var18] * (1.0F + MathHelper.cos(var3 * 1.5F + (float)var18) * 0.01F - var17);
      }

      this.guardianEye.rotationPointZ = -8.25F;
      Object var27 = Minecraft.getMinecraft().getRenderViewEntity();
      if (var9.hasTargetedEntity()) {
         var27 = var9.getTargetedEntity();
      }

      if (var27 != null) {
         Vec3 var19 = ((Entity)var27).getPositionEyes(0.0F);
         Vec3 var20 = var7.getPositionEyes(0.0F);
         double var21 = var19.yCoord - var20.yCoord;
         if (var21 > (double)0.0F) {
            this.guardianEye.rotationPointY = 0.0F;
         } else {
            this.guardianEye.rotationPointY = 1.0F;
         }

         Vec3 var23 = var7.getLook(0.0F);
         var23 = new Vec3(var23.xCoord, (double)0.0F, var23.zCoord);
         Vec3 var24 = (new Vec3(var20.xCoord - var19.xCoord, (double)0.0F, var20.zCoord - var19.zCoord)).normalize().W(((float)Math.PI / 2F));
         double var25 = var23.dotProduct(var24);
         this.guardianEye.rotationPointX = MathHelper.sqrt_float((float)Math.abs(var25)) * 2.0F * (float)Math.signum(var25);
      }

      this.guardianEye.showModel = true;
      float var28 = var9.C(var10);
      this.o[0].rotateAngleY = MathHelper.sin(var28) * (float)Math.PI * 0.05F;
      this.o[1].rotateAngleY = MathHelper.sin(var28) * (float)Math.PI * 0.1F;
      this.o[1].rotationPointX = -1.5F;
      this.o[1].rotationPointY = 0.5F;
      this.o[1].rotationPointZ = 14.0F;
      this.o[2].rotateAngleY = MathHelper.sin(var28) * (float)Math.PI * 0.15F;
      this.o[2].rotationPointX = 0.5F;
      this.o[2].rotationPointY = 0.5F;
      this.o[2].rotationPointZ = 6.0F;
   }
}
