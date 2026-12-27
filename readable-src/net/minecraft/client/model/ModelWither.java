package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;

public class ModelWither extends ModelBase {
   public ModelRenderer[] T;
   public ModelRenderer[] i;

   public ModelWither(float var1) {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.T = new ModelRenderer[3];
      this.T[0] = new ModelRenderer(this, 0, 16);
      this.T[0].addBox(-10.0F, 3.9F, -0.5F, 20, 3, 3, var1);
      this.T[1] = (new ModelRenderer(this)).C(this.textureWidth, this.textureHeight);
      this.T[1].setRotationPoint(-2.0F, 6.9F, -0.5F);
      this.T[1].setTextureOffset(0, 22).addBox(0.0F, 0.0F, 0.0F, 3, 10, 3, var1);
      this.T[1].setTextureOffset(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11, 2, 2, var1);
      this.T[1].setTextureOffset(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11, 2, 2, var1);
      this.T[1].setTextureOffset(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11, 2, 2, var1);
      this.T[2] = new ModelRenderer(this, 12, 22);
      this.T[2].addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, var1);
      this.i = new ModelRenderer[3];
      this.i[0] = new ModelRenderer(this, 0, 0);
      this.i[0].addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, var1);
      this.i[1] = new ModelRenderer(this, 32, 0);
      this.i[1].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
      this.i[1].rotationPointX = -8.0F;
      this.i[1].rotationPointY = 4.0F;
      this.i[2] = new ModelRenderer(this, 32, 0);
      this.i[2].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
      this.i[2].rotationPointX = 10.0F;
      this.i[2].rotationPointY = 4.0F;
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);

      for(ModelRenderer var12 : this.i) {
         var12.Y(var7);
      }

      for(ModelRenderer var16 : this.T) {
         var16.Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      float var8 = MathHelper.cos(var3 * 0.1F);
      this.T[1].rotateAngleX = (0.065F + 0.05F * var8) * (float)Math.PI;
      this.T[2].setRotationPoint(-2.0F, 6.9F + MathHelper.cos(this.T[1].rotateAngleX) * 10.0F, -0.5F + MathHelper.sin(this.T[1].rotateAngleX) * 10.0F);
      this.T[2].rotateAngleX = (0.265F + 0.1F * var8) * (float)Math.PI;
      this.i[0].rotateAngleY = var4 / (180F / (float)Math.PI);
      this.i[0].rotateAngleX = var5 / (180F / (float)Math.PI);
   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      EntityWither var6 = (EntityWither)var1;

      for(int var7 = 1; var7 < 3; ++var7) {
         this.i[var7].rotateAngleY = (var6.Z(var7 - 1) - var1.renderYawOffset) / (180F / (float)Math.PI);
         this.i[var7].rotateAngleX = var6.A(var7 - 1) / (180F / (float)Math.PI);
      }

   }
}
