package net.minecraft.client.renderer.culling;

public class ClippingHelper {
   public float[][] frustum = new float[6][4];
   public float[] projectionMatrix = new float[16];
   public float[] modelviewMatrix = new float[16];
   public float[] c = new float[16];
   public boolean C = false;

   public float X(float[] var1, float var2, float var3, float var4) {
      return var1[0] * var2 + var1[1] * var3 + var1[2] * var4 + var1[3];
   }

   public boolean isBoxInFrustum(double var1, double var3, double var5, double var7, double var9, double var11) {
      if (this.C) {
         return true;
      } else {
         float var14 = (float)var1;
         float var15 = (float)var3;
         float var16 = (float)var5;
         float var17 = (float)var7;
         float var18 = (float)var9;
         float var19 = (float)var11;

         for(int var20 = 0; var20 < 6; ++var20) {
            float[] var21 = this.frustum[var20];
            float var22 = var21[0];
            float var23 = var21[1];
            float var24 = var21[2];
            float var25 = var21[3];
            if (var22 * var14 + var23 * var15 + var24 * var16 + var25 <= 0.0F && var22 * var17 + var23 * var15 + var24 * var16 + var25 <= 0.0F && var22 * var14 + var23 * var18 + var24 * var16 + var25 <= 0.0F && var22 * var17 + var23 * var18 + var24 * var16 + var25 <= 0.0F && var22 * var14 + var23 * var15 + var24 * var19 + var25 <= 0.0F && var22 * var17 + var23 * var15 + var24 * var19 + var25 <= 0.0F && var22 * var14 + var23 * var18 + var24 * var19 + var25 <= 0.0F && var22 * var17 + var23 * var18 + var24 * var19 + var25 <= 0.0F) {
               return false;
            }
         }

         return true;
      }
   }

   public boolean a(double var1, double var3, double var5, double var7, double var9, double var11) {
      if (this.C) {
         return true;
      } else {
         float var14 = (float)var1;
         float var15 = (float)var3;
         float var16 = (float)var5;
         float var17 = (float)var7;
         float var18 = (float)var9;
         float var19 = (float)var11;

         for(int var20 = 0; var20 < 6; ++var20) {
            float[] var21 = this.frustum[var20];
            float var22 = var21[0];
            float var23 = var21[1];
            float var24 = var21[2];
            float var25 = var21[3];
            if (var20 < 4) {
               if (var22 * var14 + var23 * var15 + var24 * var16 + var25 <= 0.0F || var22 * var17 + var23 * var15 + var24 * var16 + var25 <= 0.0F || var22 * var14 + var23 * var18 + var24 * var16 + var25 <= 0.0F || var22 * var17 + var23 * var18 + var24 * var16 + var25 <= 0.0F || var22 * var14 + var23 * var15 + var24 * var19 + var25 <= 0.0F || var22 * var17 + var23 * var15 + var24 * var19 + var25 <= 0.0F || var22 * var14 + var23 * var18 + var24 * var19 + var25 <= 0.0F || var22 * var17 + var23 * var18 + var24 * var19 + var25 <= 0.0F) {
                  return false;
               }
            } else if (var22 * var14 + var23 * var15 + var24 * var16 + var25 <= 0.0F && var22 * var17 + var23 * var15 + var24 * var16 + var25 <= 0.0F && var22 * var14 + var23 * var18 + var24 * var16 + var25 <= 0.0F && var22 * var17 + var23 * var18 + var24 * var16 + var25 <= 0.0F && var22 * var14 + var23 * var15 + var24 * var19 + var25 <= 0.0F && var22 * var17 + var23 * var15 + var24 * var19 + var25 <= 0.0F && var22 * var14 + var23 * var18 + var24 * var19 + var25 <= 0.0F && var22 * var17 + var23 * var18 + var24 * var19 + var25 <= 0.0F) {
               return false;
            }
         }

         return true;
      }
   }
}
