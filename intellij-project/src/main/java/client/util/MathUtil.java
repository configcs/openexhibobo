package client.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MathUtil {
   public static int randomInt(int var0, int var1) {
      return (int)(Math.random() * (double)(var0 - var1)) + var1;
   }

   public static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : Math.min(var0, var2);
   }

   public static double lerp(double var0, double var2, double var4) {
      return var2 + var0 * (var4 - var2);
   }

   public static float lerp(float var0, float var1, float var2) {
      return var0 + var2 * (var1 - var0);
   }

   public static double round(double var0, int var2) {
      if (!Double.isInfinite(var0) && !Double.isNaN(var0) && var2 >= 0) {
         BigDecimal var3 = new BigDecimal(Double.toString(var0));
         var3 = var3.setScale(var2, RoundingMode.HALF_UP);
         return var3.doubleValue();
      } else {
         return var0;
      }
   }

   public static double roundToMultiple(double var0, double var2) {
      double var4 = (double)1.0F / var2;
      return (double)Math.round(var0 * var4) / var4;
   }

   public static boolean isWholeNumber(Double var0) {
      return var0 == Math.floor(var0) && !Double.isInfinite(var0);
   }

   public static double roundToHalf(double var0) {
      return (double)Math.round(var0 * (double)2.0F) / (double)2.0F;
   }

   public static float gaussian(float var0, float var1) {
      if (var1 <= 1.0E-5F) {
         return var0 == 0.0F ? 1.0F : 0.0F;
      } else {
         double var2 = (double)1.0F / Math.sqrt((Math.PI * 2D) * (double)(var1 * var1));
         return (float)(var2 * Math.exp((double)(-(var0 * var0)) / ((double)2.0F * (double)(var1 * var1))));
      }
   }
}
