package client.minecraft;

import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.util.MathHelper;

public class ClippingHelperShadow extends ClippingHelper {
   public static final ClippingHelperShadow INSTANCE = new ClippingHelperShadow();
   float[] amountArray = new float[6];
   float[][] amountMatrix = new float[10][4];
   int planeCount;
   float[] amountArray_2 = new float[16];
   float[] amountArray_3 = new float[4];

   public boolean isBoxInFrustum(double var1, double var3, double var5, double var7, double var9, double var11) {
      for(int var14 = 0; var14 < this.planeCount; ++var14) {
         float[] var15 = this.amountMatrix[var14];
         if (this.dotPlane(var15, var1, var3, var5) <= (double)0.0F && this.dotPlane(var15, var7, var3, var5) <= (double)0.0F && this.dotPlane(var15, var1, var9, var5) <= (double)0.0F && this.dotPlane(var15, var7, var9, var5) <= (double)0.0F && this.dotPlane(var15, var1, var3, var11) <= (double)0.0F && this.dotPlane(var15, var7, var3, var11) <= (double)0.0F && this.dotPlane(var15, var1, var9, var11) <= (double)0.0F && this.dotPlane(var15, var7, var9, var11) <= (double)0.0F) {
            return false;
         }
      }

      return true;
   }

   public double dotPlane(float[] var1, double var2, double var4, double var6) {
      return (double)var1[0] * var2 + (double)var1[1] * var4 + (double)var1[2] * var6 + (double)var1[3];
   }

   public double dotVec3(float[] var1, float[] var2) {
      return (double)var1[0] * (double)var2[0] + (double)var1[1] * (double)var2[1] + (double)var1[2] * (double)var2[2];
   }

   public static ClippingHelper getClippingHelper() {
      INSTANCE.updateFrustum();
      return INSTANCE;
   }

   public void normalizePlane(float[] var1) {
      float var2 = MathHelper.sqrt_float(var1[0] * var1[0] + var1[1] * var1[1] + var1[2] * var1[2]);
      var1[0] /= var2;
      var1[1] /= var2;
      var1[2] /= var2;
      var1[3] /= var2;
   }

   public void normalizeVec3(float[] var1) {
      float var2 = MathHelper.sqrt_float(var1[0] * var1[0] + var1[1] * var1[1] + var1[2] * var1[2]);
      if (var2 == 0.0F) {
         var2 = 1.0F;
      }

      var1[0] /= var2;
      var1[1] /= var2;
      var1[2] /= var2;
   }

   public void setPlane(float[] var1, float var2, float var3, float var4, float var5) {
      float var6 = (float)Math.sqrt((double)(var2 * var2 + var3 * var3 + var4 * var4));
      var1[0] = var2 / var6;
      var1[1] = var3 / var6;
      var1[2] = var4 / var6;
      var1[3] = var5 / var6;
   }

   public void copyPlane(float[] var1, float[] var2) {
      var1[0] = var2[0];
      var1[1] = var2[1];
      var1[2] = var2[2];
      var1[3] = var2[3];
   }

   public void crossProduct(float[] var1, float[] var2, float[] var3) {
      var1[0] = var2[1] * var3[2] - var2[2] * var3[1];
      var1[1] = var2[2] * var3[0] - var2[0] * var3[2];
      var1[2] = var2[0] * var3[1] - var2[1] * var3[0];
   }

   public void addPlane(float[] var1) {
      this.copyPlane(this.amountMatrix[this.planeCount++], var1);
   }

   public float length3(float var1, float var2, float var3) {
      return (float)Math.sqrt((double)(var1 * var1 + var2 * var2 + var3 * var3));
   }

   public float distance3(float var1, float var2, float var3, float var4, float var5, float var6) {
      return this.length3(var1 - var4, var2 - var5, var3 - var6);
   }

   public void intersectPlanes(float[] var1, float[] var2, float[] var3, float[] var4) {
      this.crossProduct(this.amountArray_3, var2, var3);
      this.crossProduct(var1, this.amountArray_3, var4);
      this.normalizeVec3(var1);
      float var5 = (float)this.dotVec3(var2, var3);
      float var6 = (float)this.dotVec3(var1, var3);
      float var7 = this.distance3(var1[0], var1[1], var1[2], var3[0] * var6, var3[1] * var6, var3[2] * var6);
      float var8 = this.distance3(var2[0], var2[1], var2[2], var3[0] * var5, var3[1] * var5, var3[2] * var5);
      float var9 = var7 / var8;
      float var10 = (float)this.dotVec3(var1, var2);
      float var11 = this.distance3(var1[0], var1[1], var1[2], var2[0] * var10, var2[1] * var10, var2[2] * var10);
      float var12 = this.distance3(var3[0], var3[1], var3[2], var2[0] * var5, var2[1] * var5, var2[2] * var5);
      float var13 = var11 / var12;
      var1[3] = var2[3] * var9 + var3[3] * var13;
   }

   public void updateFrustum() {
      float[] var1 = this.projectionMatrix;
      float[] var2 = this.modelviewMatrix;
      float[] var3 = this.c;
      System.arraycopy(Shaders.amountArray_10, 0, var1, 0, 16);
      System.arraycopy(Shaders.amountArray_12, 0, var2, 0, 16);
      MatrixUtils.multiplyMat4(var3, var2, var1);
      this.setPlane(this.frustum[0], var3[3] - var3[0], var3[7] - var3[4], var3[11] - var3[8], var3[15] - var3[12]);
      this.setPlane(this.frustum[1], var3[3] + var3[0], var3[7] + var3[4], var3[11] + var3[8], var3[15] + var3[12]);
      this.setPlane(this.frustum[2], var3[3] + var3[1], var3[7] + var3[5], var3[11] + var3[9], var3[15] + var3[13]);
      this.setPlane(this.frustum[3], var3[3] - var3[1], var3[7] - var3[5], var3[11] - var3[9], var3[15] - var3[13]);
      this.setPlane(this.frustum[4], var3[3] - var3[2], var3[7] - var3[6], var3[11] - var3[10], var3[15] - var3[14]);
      this.setPlane(this.frustum[5], var3[3] + var3[2], var3[7] + var3[6], var3[11] + var3[10], var3[15] + var3[14]);
      float[] var4 = Shaders.amountArray_5;
      float var5 = (float)this.dotVec3(this.frustum[0], var4);
      float var6 = (float)this.dotVec3(this.frustum[1], var4);
      float var7 = (float)this.dotVec3(this.frustum[2], var4);
      float var8 = (float)this.dotVec3(this.frustum[3], var4);
      float var9 = (float)this.dotVec3(this.frustum[4], var4);
      float var10 = (float)this.dotVec3(this.frustum[5], var4);
      this.planeCount = 0;
      if (var5 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[0]);
         if (var5 > 0.0F) {
            if (var7 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[0], this.frustum[2], var4);
            }

            if (var8 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[0], this.frustum[3], var4);
            }

            if (var9 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[0], this.frustum[4], var4);
            }

            if (var10 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[0], this.frustum[5], var4);
            }
         }
      }

      if (var6 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[1]);
         if (var6 > 0.0F) {
            if (var7 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[1], this.frustum[2], var4);
            }

            if (var8 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[1], this.frustum[3], var4);
            }

            if (var9 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[1], this.frustum[4], var4);
            }

            if (var10 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[1], this.frustum[5], var4);
            }
         }
      }

      if (var7 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[2]);
         if (var7 > 0.0F) {
            if (var5 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[2], this.frustum[0], var4);
            }

            if (var6 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[2], this.frustum[1], var4);
            }

            if (var9 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[2], this.frustum[4], var4);
            }

            if (var10 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[2], this.frustum[5], var4);
            }
         }
      }

      if (var8 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[3]);
         if (var8 > 0.0F) {
            if (var5 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[3], this.frustum[0], var4);
            }

            if (var6 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[3], this.frustum[1], var4);
            }

            if (var9 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[3], this.frustum[4], var4);
            }

            if (var10 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[3], this.frustum[5], var4);
            }
         }
      }

      if (var9 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[4]);
         if (var9 > 0.0F) {
            if (var5 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[4], this.frustum[0], var4);
            }

            if (var6 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[4], this.frustum[1], var4);
            }

            if (var7 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[4], this.frustum[2], var4);
            }

            if (var8 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[4], this.frustum[3], var4);
            }
         }
      }

      if (var10 >= 0.0F) {
         this.copyPlane(this.amountMatrix[this.planeCount++], this.frustum[5]);
         if (var10 > 0.0F) {
            if (var5 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[5], this.frustum[0], var4);
            }

            if (var6 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[5], this.frustum[1], var4);
            }

            if (var7 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[5], this.frustum[2], var4);
            }

            if (var8 < 0.0F) {
               this.intersectPlanes(this.amountMatrix[this.planeCount++], this.frustum[5], this.frustum[3], var4);
            }
         }
      }

   }
}
