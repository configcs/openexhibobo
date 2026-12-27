package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSilverfish extends ModelBase {
   public ModelRenderer[] silverfishBodyParts = new ModelRenderer[7];
   public ModelRenderer[] silverfishWings;
   public float[] h = new float[7];
   public static final int[][] a = new int[][]{{3, 2, 2}, {4, 3, 2}, {6, 4, 3}, {3, 3, 3}, {2, 2, 3}, {2, 1, 2}, {1, 1, 2}};
   public static final int[][] L = new int[][]{{0, 0}, {0, 4}, {0, 9}, {0, 16}, {0, 22}, {11, 0}, {13, 4}};

   public ModelSilverfish() {
      float var2 = -3.5F;

      for(int var3 = 0; var3 < this.silverfishBodyParts.length; ++var3) {
         this.silverfishBodyParts[var3] = new ModelRenderer(this, L[var3][0], L[var3][1]);
         this.silverfishBodyParts[var3].addBox((float)a[var3][0] * -0.5F, 0.0F, (float)a[var3][2] * -0.5F, a[var3][0], a[var3][1], a[var3][2]);
         this.silverfishBodyParts[var3].setRotationPoint(0.0F, (float)(24 - a[var3][1]), var2);
         this.h[var3] = var2;
         if (var3 < this.silverfishBodyParts.length - 1) {
            var2 += (float)(a[var3][2] + a[var3 + 1][2]) * 0.5F;
         }
      }

      this.silverfishWings = new ModelRenderer[3];
      this.silverfishWings[0] = new ModelRenderer(this, 20, 0);
      this.silverfishWings[0].addBox(-5.0F, 0.0F, (float)a[2][2] * -0.5F, 10, 8, a[2][2]);
      this.silverfishWings[0].setRotationPoint(0.0F, 16.0F, this.h[2]);
      this.silverfishWings[1] = new ModelRenderer(this, 20, 11);
      this.silverfishWings[1].addBox(-3.0F, 0.0F, (float)a[4][2] * -0.5F, 6, 4, a[4][2]);
      this.silverfishWings[1].setRotationPoint(0.0F, 20.0F, this.h[4]);
      this.silverfishWings[2] = new ModelRenderer(this, 20, 18);
      this.silverfishWings[2].addBox(-3.0F, 0.0F, (float)a[4][2] * -0.5F, 6, 5, a[1][2]);
      this.silverfishWings[2].setRotationPoint(0.0F, 19.0F, this.h[1]);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);

      for(int var9 = 0; var9 < this.silverfishBodyParts.length; ++var9) {
         this.silverfishBodyParts[var9].Y(var7);
      }

      for(int var10 = 0; var10 < this.silverfishWings.length; ++var10) {
         this.silverfishWings[var10].Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      for(int var9 = 0; var9 < this.silverfishBodyParts.length; ++var9) {
         this.silverfishBodyParts[var9].rotateAngleY = MathHelper.cos(var3 * 0.9F + (float)var9 * 0.15F * (float)Math.PI) * (float)Math.PI * 0.05F * (float)(1 + Math.abs(var9 - 2));
         this.silverfishBodyParts[var9].rotationPointX = MathHelper.sin(var3 * 0.9F + (float)var9 * 0.15F * (float)Math.PI) * (float)Math.PI * 0.2F * (float)Math.abs(var9 - 2);
      }

      this.silverfishWings[0].rotateAngleY = this.silverfishBodyParts[2].rotateAngleY;
      this.silverfishWings[1].rotateAngleY = this.silverfishBodyParts[4].rotateAngleY;
      this.silverfishWings[1].rotationPointX = this.silverfishBodyParts[4].rotationPointX;
      this.silverfishWings[2].rotateAngleY = this.silverfishBodyParts[1].rotateAngleY;
      this.silverfishWings[2].rotationPointX = this.silverfishBodyParts[1].rotationPointX;
   }
}
