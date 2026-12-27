package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorSimplex {
   public static int[][] k = new int[][]{{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}};
   public static final double Z = Math.sqrt((double)3.0F);
   public int[] L;
   public double U;
   public double J;
   public double Q;
   public static final double l;
   public static final double r;

   public NoiseGeneratorSimplex() {
      this(new Random());
   }

   public NoiseGeneratorSimplex(Random var1) {
      this.L = new int[512];
      this.U = var1.nextDouble() * (double)256.0F;
      this.J = var1.nextDouble() * (double)256.0F;
      this.Q = var1.nextDouble() * (double)256.0F;

      for(int var2 = 0; var2 < 256; this.L[var2] = var2++) {
      }

      for(int var5 = 0; var5 < 256; ++var5) {
         int var3 = var1.nextInt(256 - var5) + var5;
         int var4 = this.L[var5];
         this.L[var5] = this.L[var3];
         this.L[var3] = var4;
         this.L[var5 + 256] = this.L[var5];
      }

   }

   public static int h(double var0) {
      return var0 > (double)0.0F ? (int)var0 : (int)var0 - 1;
   }

   public static double k(int[] var0, double var1, double var3) {
      return (double)var0[0] * var1 + (double)var0[1] * var3;
   }

   public double q(double var1, double var3) {
      double var6 = (double)0.5F * (Z - (double)1.0F);
      double var8 = (var1 + var3) * var6;
      int var10 = h(var1 + var8);
      int var11 = h(var3 + var8);
      double var12 = ((double)3.0F - Z) / (double)6.0F;
      double var14 = (double)(var10 + var11) * var12;
      double var16 = (double)var10 - var14;
      double var18 = (double)var11 - var14;
      double var20 = var1 - var16;
      double var22 = var3 - var18;
      byte var24;
      byte var25;
      if (var20 > var22) {
         var24 = 1;
         var25 = 0;
      } else {
         var24 = 0;
         var25 = 1;
      }

      double var26 = var20 - (double)var24 + var12;
      double var28 = var22 - (double)var25 + var12;
      double var30 = var20 - (double)1.0F + (double)2.0F * var12;
      double var32 = var22 - (double)1.0F + (double)2.0F * var12;
      int var34 = var10 & 255;
      int var35 = var11 & 255;
      int var36 = this.L[var34 + this.L[var35]] % 12;
      int var37 = this.L[var34 + var24 + this.L[var35 + var25]] % 12;
      int var38 = this.L[var34 + 1 + this.L[var35 + 1]] % 12;
      double var39 = (double)0.5F - var20 * var20 - var22 * var22;
      double var41;
      if (var39 < (double)0.0F) {
         var41 = (double)0.0F;
      } else {
         var39 *= var39;
         var41 = var39 * var39 * k(k[var36], var20, var22);
      }

      double var43 = (double)0.5F - var26 * var26 - var28 * var28;
      double var45;
      if (var43 < (double)0.0F) {
         var45 = (double)0.0F;
      } else {
         var43 *= var43;
         var45 = var43 * var43 * k(k[var37], var26, var28);
      }

      double var47 = (double)0.5F - var30 * var30 - var32 * var32;
      double var49;
      if (var47 < (double)0.0F) {
         var49 = (double)0.0F;
      } else {
         var47 *= var47;
         var49 = var47 * var47 * k(k[var38], var30, var32);
      }

      return (double)70.0F * (var41 + var45 + var49);
   }

   public void s(double[] var1, double var2, double var4, int var6, int var7, double var8, double var10, double var12) {
      int var15 = 0;

      for(int var16 = 0; var16 < var7; ++var16) {
         double var17 = (var4 + (double)var16) * var10 + this.J;

         for(int var19 = 0; var19 < var6; ++var19) {
            double var20 = (var2 + (double)var19) * var8 + this.U;
            double var22 = (var20 + var17) * l;
            int var24 = h(var20 + var22);
            int var25 = h(var17 + var22);
            double var26 = (double)(var24 + var25) * r;
            double var28 = (double)var24 - var26;
            double var30 = (double)var25 - var26;
            double var32 = var20 - var28;
            double var34 = var17 - var30;
            byte var36;
            byte var37;
            if (var32 > var34) {
               var36 = 1;
               var37 = 0;
            } else {
               var36 = 0;
               var37 = 1;
            }

            double var38 = var32 - (double)var36 + r;
            double var40 = var34 - (double)var37 + r;
            double var42 = var32 - (double)1.0F + (double)2.0F * r;
            double var44 = var34 - (double)1.0F + (double)2.0F * r;
            int var46 = var24 & 255;
            int var47 = var25 & 255;
            int var48 = this.L[var46 + this.L[var47]] % 12;
            int var49 = this.L[var46 + var36 + this.L[var47 + var37]] % 12;
            int var50 = this.L[var46 + 1 + this.L[var47 + 1]] % 12;
            double var51 = (double)0.5F - var32 * var32 - var34 * var34;
            double var53;
            if (var51 < (double)0.0F) {
               var53 = (double)0.0F;
            } else {
               var51 *= var51;
               var53 = var51 * var51 * k(k[var48], var32, var34);
            }

            double var55 = (double)0.5F - var38 * var38 - var40 * var40;
            double var57;
            if (var55 < (double)0.0F) {
               var57 = (double)0.0F;
            } else {
               var55 *= var55;
               var57 = var55 * var55 * k(k[var49], var38, var40);
            }

            double var59 = (double)0.5F - var42 * var42 - var44 * var44;
            double var61;
            if (var59 < (double)0.0F) {
               var61 = (double)0.0F;
            } else {
               var59 *= var59;
               var61 = var59 * var59 * k(k[var50], var42, var44);
            }

            int var63 = var15++;
            var1[var63] += (double)70.0F * (var53 + var57 + var61) * var12;
         }
      }

   }

   static {
      l = (double)0.5F * (Z - (double)1.0F);
      r = ((double)3.0F - Z) / (double)6.0F;
   }
}
