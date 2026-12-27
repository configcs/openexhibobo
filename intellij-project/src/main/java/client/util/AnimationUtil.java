package client.util;

public class AnimationUtil {
   public static float currentAngle = 0.0F;
   public static boolean flag = false;
   public static double speed;

   public static float approach(float var0, float var1, float var2) {
      float var4 = (float)(speed * (double)(var2 / 1000.0F));
      if (var0 < var1) {
         if (var0 + var4 < var1) {
            float var10000 = var0 + var4;
         }

         var0 = var1;
      }

      if (var0 - var4 > var1) {
         float var5 = var0 - var4;
      }

      return var1;
   }

   public static float smoothApproach(float var0, float var1, float var2, float var3) {
      return approach(var0, var1, Math.max(10.0F, Math.abs(var0 - var1) * var2) * var3);
   }

   public static float advanceAngle() {
      currentAngle += (float)speed;
      if (currentAngle > 360.0F) {
         currentAngle = 0.0F;
      }

      return currentAngle;
   }

   public static double approachDouble(double var0, double var2, long var4, double var6) {
      if (var0 == var2) {
         return var0;
      } else {
         double var8 = Math.max(var6 * (double)Math.max(1L, var4) / 16.666666666666668, 0.1);
         return var2 + net.minecraft.util.MathHelper.clampDouble(var0 - var2, -var8, var8);
      }
   }

   public static float interpolate(float var0, float var1, long var2, float var4) {
      if (var0 == var1) {
         return var1;
      } else if (var4 <= 0.0F) {
         return var1;
      } else if (var2 <= 0L) {
         return var0;
      } else {
         float var5 = Math.min(1.0F, (float)var2 / var4);
         return var0 + (var1 - var0) * var5;
      }
   }

   public static double interpolateDouble(double var0, double var2, long var4, double var6) {
      if (var0 == var2) {
         return var2;
      } else if (var6 <= (double)0.0F) {
         return var2;
      } else if (var4 <= 0L) {
         return var0;
      } else {
         double var8 = Math.min((double)1.0F, (double)var4 / var6);
         return var0 + (var2 - var0) * var8;
      }
   }

   public static float easeOutCubic(float var0) {
      float var1 = net.minecraft.util.MathHelper.clamp_float(var0, 0.0F, 1.0F);
      return 1.0F - (float)Math.pow((double)(1.0F - var1), (double)3.0F);
   }
}
