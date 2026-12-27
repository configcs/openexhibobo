package net.minecraft.util;

import client.util.MathUtils;
import java.util.Random;
import java.util.UUID;

public class MathHelper {
   public static final float r = sqrt_float(2.0F);
   public static final int SIN_BITS = 12;
   public static final int SIN_MASK = 4095;
   public static final int SIN_COUNT = 4096;
   public static final int SIN_COUNT_QUARTER = 1024;
   public static final float PI = MathUtils.roundTo8Decimals(Math.PI);
   public static final float PI2 = MathUtils.roundTo8Decimals((Math.PI * 2D));
   public static final float HALF_PI = MathUtils.roundTo8Decimals((Math.PI / 2D));
   public static final float RAD_TO_INDEX = MathUtils.roundTo8Decimals(651.8986469044033);
   public static final float DEG_TO_RAD = MathUtils.roundTo8Decimals((Math.PI / 180D));
   public static final float[] FAST_SIN_TABLE = new float[4096];
   public static boolean fastMath = false;
   public static final float[] SIN_TABLE = new float[65536];
   public static final int[] multiplyDeBruijnBitPosition;
   public static final double ASIN_MAGIC;
   public static final double[] ASIN_TABLE;
   public static final double[] x;

   public static float sin(float var0) {
      return fastMath ? FAST_SIN_TABLE[(int)(var0 * RAD_TO_INDEX) & 4095] : SIN_TABLE[(int)(var0 * 10430.378F) & '\uffff'];
   }

   public static float cos(float var0) {
      return fastMath ? FAST_SIN_TABLE[(int)(var0 * RAD_TO_INDEX + 1024.0F) & 4095] : SIN_TABLE[(int)(var0 * 10430.378F + 16384.0F) & '\uffff'];
   }

   public static float sqrt_float(float var0) {
      return (float)Math.sqrt((double)var0);
   }

   public static float sqrt_double(double var0) {
      return (float)Math.sqrt(var0);
   }

   public static int floorFloat(float var0) {
      int var1 = (int)var0;
      return var0 < (float)var1 ? var1 - 1 : var1;
   }

   public static int truncateDoubleToInt(double var0) {
      return (int)(var0 + (double)1024.0F) - 1024;
   }

   public static int floorDouble(double var0) {
      int var2 = (int)var0;
      return var0 < (double)var2 ? var2 - 1 : var2;
   }

   public static long floor_double_long(double var0) {
      long var2 = (long)var0;
      return var0 < (double)var2 ? var2 - 1L : var2;
   }

   public static int absFloor(double var0) {
      return (int)(var0 >= (double)0.0F ? var0 : -var0 + (double)1.0F);
   }

   public static float abs(float var0) {
      return var0 >= 0.0F ? var0 : -var0;
   }

   public static int abs_int(int var0) {
      return var0 >= 0 ? var0 : -var0;
   }

   public static int ceilFloat(float var0) {
      int var1 = (int)var0;
      return var0 > (float)var1 ? var1 + 1 : var1;
   }

   public static int ceilDouble(double var0) {
      int var2 = (int)var0;
      return var0 > (double)var2 ? var2 + 1 : var2;
   }

   public static int clamp_int(int var0, int var1, int var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   public static float clamp_float(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   public static double clampDouble(double var0, double var2, double var4) {
      return var0 < var2 ? var2 : (var0 > var4 ? var4 : var0);
   }

   public static double denormalizeClamp(double var0, double var2, double var4) {
      return var4 < (double)0.0F ? var0 : (var4 > (double)1.0F ? var2 : var0 + (var2 - var0) * var4);
   }

   public static double abs_max(double var0, double var2) {
      if (var0 < (double)0.0F) {
         var0 = -var0;
      }

      if (var2 < (double)0.0F) {
         var2 = -var2;
      }

      return var0 > var2 ? var0 : var2;
   }

   public static int bucketInt(int var0, int var1) {
      return var0 < 0 ? -((-var0 - 1) / var1) - 1 : var0 / var1;
   }

   public static int getRandomIntegerInRange(Random var0, int var1, int var2) {
      return var1 >= var2 ? var1 : var0.nextInt(var2 - var1 + 1) + var1;
   }

   public static float randomFloatClamp(Random var0, float var1, float var2) {
      return var1 >= var2 ? var1 : var0.nextFloat() * (var2 - var1) + var1;
   }

   public static double getRandomDoubleInRange(Random var0, double var1, double var3) {
      return var1 >= var3 ? var1 : var0.nextDouble() * (var3 - var1) + var1;
   }

   public static double average(long[] var0) {
      long var2 = 0L;

      for(long var7 : var0) {
         var2 += var7;
      }

      return (double)var2 / (double)var0.length;
   }

   public static boolean epsilonEquals(float var0, float var1) {
      return abs(var1 - var0) < 1.0E-5F;
   }

   public static int normalizeAngle(int var0, int var1) {
      return (var0 % var1 + var1) % var1;
   }

   public static float wrapAngleTo180_float(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   public static double wrapAngleTo180_double(double var0) {
      var0 %= (double)360.0F;
      if (var0 >= (double)180.0F) {
         var0 -= (double)360.0F;
      }

      if (var0 < (double)-180.0F) {
         var0 += (double)360.0F;
      }

      return var0;
   }

   public static int parseIntWithDefault(String var0, int var1) {
      try {
         return Integer.parseInt(var0);
      } catch (Throwable var3) {
         return var1;
      }
   }

   public static int parseIntWithDefaultAndMax(String var0, int var1, int var2) {
      return Math.max(var2, parseIntWithDefault(var0, var1));
   }

   public static double parseDoubleWithDefault(String var0, double var1) {
      try {
         return Double.parseDouble(var0);
      } catch (Throwable var4) {
         return var1;
      }
   }

   public static double parseDoubleWithDefaultAndMax(String var0, double var1, double var3) {
      return Math.max(var3, parseDoubleWithDefault(var0, var1));
   }

   public static int roundUpToPowerOfTwo(int var0) {
      int var1 = var0 - 1;
      var1 |= var1 >> 1;
      var1 |= var1 >> 2;
      var1 |= var1 >> 4;
      var1 |= var1 >> 8;
      var1 |= var1 >> 16;
      return var1 + 1;
   }

   public static boolean isPowerOfTwo(int var0) {
      return var0 != 0 && (var0 & var0 - 1) == 0;
   }

   public static int calculateLogBaseTwoDeBruijn(int var0) {
      var0 = isPowerOfTwo(var0) ? var0 : roundUpToPowerOfTwo(var0);
      return multiplyDeBruijnBitPosition[(int)((long)var0 * 125613361L >> 27) & 31];
   }

   public static int calculateLogBaseTwo(int var0) {
      return calculateLogBaseTwoDeBruijn(var0) - (isPowerOfTwo(var0) ? 0 : 1);
   }

   public static int roundUp(int var0, int var1) {
      if (var1 == 0) {
         return 0;
      } else if (var0 == 0) {
         return var1;
      } else {
         if (var0 < 0) {
            var1 *= -1;
         }

         int var2 = var0 % var1;
         return var2 == 0 ? var0 : var0 + var1 - var2;
      }
   }

   public static int rgbFloatToInt(float var0, float var1, float var2) {
      return packRgb(floorFloat(var0 * 255.0F), floorFloat(var1 * 255.0F), floorFloat(var2 * 255.0F));
   }

   public static int packRgb(int var0, int var1, int var2) {
      int var3 = (var0 << 8) + var1;
      var3 = (var3 << 8) + var2;
      return var3;
   }

   public static int multiplyRgb(int var0, int var1) {
      int var2 = (var0 & 16711680) >> 16;
      int var3 = (var1 & 16711680) >> 16;
      int var4 = (var0 & '\uff00') >> 8;
      int var5 = (var1 & '\uff00') >> 8;
      int var6 = (var0 & 255) >> 0;
      int var7 = (var1 & 255) >> 0;
      int var8 = (int)((float)var2 * (float)var3 / 255.0F);
      int var9 = (int)((float)var4 * (float)var5 / 255.0F);
      int var10 = (int)((float)var6 * (float)var7 / 255.0F);
      return var0 & -16777216 | var8 << 16 | var9 << 8 | var10;
   }

   public static double frac(double var0) {
      return var0 - Math.floor(var0);
   }

   public static long getPositionRandom(Vec3i var0) {
      return getCoordinateRandom(var0.getX(), var0.getY(), var0.getZ());
   }

   public static long getCoordinateRandom(int var0, int var1, int var2) {
      long var3 = (long)(var0 * 3129871) ^ (long)var2 * 116129781L ^ (long)var1;
      var3 = var3 * var3 * 42317861L + var3 * 11L;
      return var3;
   }

   public static UUID getRandomUuid(Random var0) {
      long var1 = var0.nextLong() & -61441L | 16384L;
      long var3 = var0.nextLong() & 4611686018427387903L | Long.MIN_VALUE;
      return new UUID(var1, var3);
   }

   public static double inverseLerp(double var0, double var2, double var4) {
      return (var0 - var2) / (var4 - var2);
   }

   public static double atan2(double var0, double var2) {
      double var4 = var2 * var2 + var0 * var0;
      if (Double.isNaN(var4)) {
         return Double.NaN;
      } else {
         boolean var6 = var0 < (double)0.0F;
         if (var6) {
            var0 = -var0;
         }

         boolean var7 = var2 < (double)0.0F;
         if (var7) {
            var2 = -var2;
         }

         boolean var8 = var0 > var2;
         if (var8) {
            double var9 = var2;
            var2 = var0;
            var0 = var9;
         }

         double var28 = fastInverseSqrt(var4);
         var2 *= var28;
         var0 *= var28;
         double var11 = ASIN_MAGIC + var0;
         int var13 = (int)Double.doubleToRawLongBits(var11);
         double var14 = ASIN_TABLE[var13];
         double var16 = x[var13];
         double var18 = var11 - ASIN_MAGIC;
         double var20 = var0 * var16 - var2 * var18;
         double var22 = ((double)6.0F + var20 * var20) * var20 * 0.16666666666666666;
         double var24 = var14 + var22;
         if (var8) {
            var24 = (Math.PI / 2D) - var24;
         }

         if (var7) {
            var24 = Math.PI - var24;
         }

         if (var6) {
            var24 = -var24;
         }

         return var24;
      }
   }

   public static double fastInverseSqrt(double var0) {
      double var2 = (double)0.5F * var0;
      long var4 = Double.doubleToRawLongBits(var0);
      var4 = 6910469410427058090L - (var4 >> 1);
      var0 = Double.longBitsToDouble(var4);
      var0 *= (double)1.5F - var2 * var0 * var0;
      return var0;
   }

   public static int hsvToRGB(float var0, float var1, float var2) {
      int var4 = (int)(var0 * 6.0F) % 6;
      float var5 = var0 * 6.0F - (float)var4;
      float var6 = var2 * (1.0F - var1);
      float var7 = var2 * (1.0F - var5 * var1);
      float var8 = var2 * (1.0F - (1.0F - var5) * var1);
      float var9;
      float var10;
      float var11;
      switch (var4) {
         case 0:
            var9 = var2;
            var10 = var8;
            var11 = var6;
            break;
         case 1:
            var9 = var7;
            var10 = var2;
            var11 = var6;
            break;
         case 2:
            var9 = var6;
            var10 = var2;
            var11 = var8;
            break;
         case 3:
            var9 = var6;
            var10 = var7;
            var11 = var2;
            break;
         case 4:
            var9 = var8;
            var10 = var6;
            var11 = var2;
            break;
         case 5:
            var9 = var2;
            var10 = var6;
            var11 = var7;
            break;
         default:
            throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + var0 + ", " + var1 + ", " + var2);
      }

      int var12 = clamp_int((int)(var9 * 255.0F), 0, 255);
      int var13 = clamp_int((int)(var10 * 255.0F), 0, 255);
      int var14 = clamp_int((int)(var11 * 255.0F), 0, 255);
      return var12 << 16 | var13 << 8 | var14;
   }

   static {
      for(int var22 = 0; var22 < 65536; ++var22) {
         SIN_TABLE[var22] = (float)Math.sin((double)var22 * Math.PI * (double)2.0F / (double)65536.0F);
      }

      for(int var27 = 0; var27 < FAST_SIN_TABLE.length; ++var27) {
         FAST_SIN_TABLE[var27] = MathUtils.roundTo8Decimals(Math.sin((double)var27 * Math.PI * (double)2.0F / (double)4096.0F));
      }

      multiplyDeBruijnBitPosition = new int[]{0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9};
      ASIN_MAGIC = Double.longBitsToDouble(4805340802404319232L);
      ASIN_TABLE = new double[257];
      x = new double[257];

      for(int var28 = 0; var28 < 257; ++var28) {
         double var23 = (double)var28 / (double)256.0F;
         double var25 = Math.asin(var23);
         x[var28] = Math.cos(var25);
         ASIN_TABLE[var28] = var25;
      }

   }
}
