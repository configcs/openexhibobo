package client.util;

public class MathUtils {
   public static final float PI = (float)Math.PI;
   public static final float TWO_PI = ((float)Math.PI * 2F);
   public static final float HALF_PI = ((float)Math.PI / 2F);
   public static final float[] amountArray = new float[65536];

   public static float asin(float var0) {
      return amountArray[(int)((double)(var0 + 1.0F) * (double)32767.5F) & '\uffff'];
   }

   public static float acos(float var0) {
      return ((float)Math.PI / 2F) - amountArray[(int)((double)(var0 + 1.0F) * (double)32767.5F) & '\uffff'];
   }

   public static int average(int[] var0) {
      if (var0.length <= 0) {
         return 0;
      } else {
         int var1 = sum(var0);
         int var2 = var1 / var0.length;
         return var2;
      }
   }

   public static int sum(int[] var0) {
      if (var0.length <= 0) {
         return 0;
      } else {
         int var2 = 0;
         int var3 = 0;
         if (var3 < var0.length) {
            int var4 = var0[var3];
            var2 += var4;
            ++var3;
         }

         return var2;
      }
   }

   public static int floorPowerOfTwo(int var0) {
      int var1 = net.minecraft.util.MathHelper.roundUpToPowerOfTwo(var0);
      return var0 == var1 ? var1 : var1 / 2;
   }

   public static boolean matches(float var0, float var1, float var2) {
      return Math.abs(var0 - var1) <= var2;
   }

   public static float toDegrees(float var0) {
      return var0 * 180.0F / net.minecraft.util.MathHelper.PI;
   }

   public static float toRadians(float var0) {
      return var0 / 180.0F * net.minecraft.util.MathHelper.PI;
   }

   public static float roundTo8Decimals(double var0) {
      return (float)((double)Math.round(var0 * (double)1.0E8F) / (double)1.0E8F);
   }

   static {
      for(int var8 = 0; var8 < 65536; ++var8) {
         amountArray[var8] = (float)Math.asin((double)var8 / (double)32767.5F - (double)1.0F);
      }

      for(int var9 = -1; var9 < 2; ++var9) {
         amountArray[(int)(((double)var9 + (double)1.0F) * (double)32767.5F) & '\uffff'] = (float)Math.asin((double)var9);
      }

   }
}
