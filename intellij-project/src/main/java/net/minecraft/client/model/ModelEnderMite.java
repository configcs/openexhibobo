package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelEnderMite extends ModelBase {
   public static final int[][] H = new int[][]{{4, 3, 2}, {6, 4, 5}, {3, 3, 1}, {1, 2, 1}};
   public static final int[][] a = new int[][]{{0, 0}, {0, 5}, {0, 14}, {0, 18}};
   public static final int J;
   public final ModelRenderer[] B;

   public ModelEnderMite() {
      this.B = new ModelRenderer[J];
      float var2 = -3.5F;

      for(int var3 = 0; var3 < this.B.length; ++var3) {
         this.B[var3] = new ModelRenderer(this, a[var3][0], a[var3][1]);
         this.B[var3].addBox((float)H[var3][0] * -0.5F, 0.0F, (float)H[var3][2] * -0.5F, H[var3][0], H[var3][1], H[var3][2]);
         this.B[var3].setRotationPoint(0.0F, (float)(24 - H[var3][1]), var2);
         if (var3 < this.B.length - 1) {
            var2 += (float)(H[var3][2] + H[var3 + 1][2]) * 0.5F;
         }
      }

   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);

      for(int var9 = 0; var9 < this.B.length; ++var9) {
         this.B[var9].Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      for(int var9 = 0; var9 < this.B.length; ++var9) {
         this.B[var9].rotateAngleY = MathHelper.cos(var3 * 0.9F + (float)var9 * 0.15F * (float)Math.PI) * (float)Math.PI * 0.01F * (float)(1 + Math.abs(var9 - 2));
         this.B[var9].rotationPointX = MathHelper.sin(var3 * 0.9F + (float)var9 * 0.15F * (float)Math.PI) * (float)Math.PI * 0.1F * (float)Math.abs(var9 - 2);
      }

   }

   static {
      J = H.length;
   }
}
