package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorImproved extends NoiseGenerator {
   public int[] permutations;
   public double xCoord;
   public double yCoord;
   public double zCoord;
   public static final double[] H = new double[]{(double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.0F, (double)-1.0F, (double)0.0F};
   public static final double[] q = new double[]{(double)1.0F, (double)1.0F, (double)-1.0F, (double)-1.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F};
   public static final double[] c = new double[]{(double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)-1.0F, (double)-1.0F, (double)1.0F, (double)1.0F, (double)-1.0F, (double)-1.0F, (double)0.0F, (double)1.0F, (double)0.0F, (double)-1.0F};
   public static final double[] g = new double[]{(double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)1.0F, (double)-1.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.0F, (double)-1.0F, (double)0.0F};
   public static final double[] P = new double[]{(double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)-1.0F, (double)-1.0F, (double)1.0F, (double)1.0F, (double)-1.0F, (double)-1.0F, (double)0.0F, (double)1.0F, (double)0.0F, (double)-1.0F};

   public NoiseGeneratorImproved() {
      this(new Random());
   }

   public NoiseGeneratorImproved(Random var1) {
      this.permutations = new int[512];
      this.xCoord = var1.nextDouble() * (double)256.0F;
      this.yCoord = var1.nextDouble() * (double)256.0F;
      this.zCoord = var1.nextDouble() * (double)256.0F;

      for(int var3 = 0; var3 < 256; this.permutations[var3] = var3++) {
      }

      for(int var6 = 0; var6 < 256; ++var6) {
         int var4 = var1.nextInt(256 - var6) + var6;
         int var5 = this.permutations[var6];
         this.permutations[var6] = this.permutations[var4];
         this.permutations[var4] = var5;
         this.permutations[var6 + 256] = this.permutations[var6];
      }

   }

   public final double lerp(double var1, double var3, double var5) {
      return var3 + var1 * (var5 - var3);
   }

   public final double d(int var1, double var2, double var4) {
      int var6 = var1 & 15;
      return g[var6] * var2 + P[var6] * var4;
   }

   public final double grad(int var1, double var2, double var4, double var6) {
      int var8 = var1 & 15;
      return H[var8] * var2 + q[var8] * var4 + c[var8] * var6;
   }

   public void populateNoiseArray(double[] var1, double var2, double var4, double var6, int var8, int var9, int var10, double var11, double var13, double var15, double var17) {
      if (var9 == 1) {
         int var20 = 0;
         int var21 = 0;
         int var22 = 0;
         int var23 = 0;
         double var24 = (double)0.0F;
         double var26 = (double)0.0F;
         int var28 = 0;
         double var29 = (double)1.0F / var17;

         for(int var31 = 0; var31 < var8; ++var31) {
            double var32 = var2 + (double)var31 * var11 + this.xCoord;
            int var34 = (int)var32;
            if (var32 < (double)var34) {
               --var34;
            }

            int var35 = var34 & 255;
            var32 -= (double)var34;
            double var36 = var32 * var32 * var32 * (var32 * (var32 * (double)6.0F - (double)15.0F) + (double)10.0F);

            for(int var38 = 0; var38 < var10; ++var38) {
               double var39 = var6 + (double)var38 * var15 + this.zCoord;
               int var41 = (int)var39;
               if (var39 < (double)var41) {
                  --var41;
               }

               int var42 = var41 & 255;
               var39 -= (double)var41;
               double var43 = var39 * var39 * var39 * (var39 * (var39 * (double)6.0F - (double)15.0F) + (double)10.0F);
               var20 = this.permutations[var35] + 0;
               var21 = this.permutations[var20] + var42;
               var22 = this.permutations[var35 + 1] + 0;
               var23 = this.permutations[var22] + var42;
               var24 = this.lerp(var36, this.d(this.permutations[var21], var32, var39), this.grad(this.permutations[var23], var32 - (double)1.0F, (double)0.0F, var39));
               var26 = this.lerp(var36, this.grad(this.permutations[var21 + 1], var32, (double)0.0F, var39 - (double)1.0F), this.grad(this.permutations[var23 + 1], var32 - (double)1.0F, (double)0.0F, var39 - (double)1.0F));
               double var45 = this.lerp(var43, var24, var26);
               int var47 = var28++;
               var1[var47] += var45 * var29;
            }
         }
      } else {
         int var67 = 0;
         double var69 = (double)1.0F / var17;
         int var72 = -1;
         int var74 = 0;
         int var25 = 0;
         int var78 = 0;
         int var27 = 0;
         int var81 = 0;
         int var83 = 0;
         double var30 = (double)0.0F;
         double var86 = (double)0.0F;
         double var87 = (double)0.0F;
         double var88 = (double)0.0F;

         for(int var89 = 0; var89 < var8; ++var89) {
            double var91 = var2 + (double)var89 * var11 + this.xCoord;
            int var93 = (int)var91;
            if (var91 < (double)var93) {
               --var93;
            }

            int var94 = var93 & 255;
            var91 -= (double)var93;
            double var95 = var91 * var91 * var91 * (var91 * (var91 * (double)6.0F - (double)15.0F) + (double)10.0F);

            for(int var96 = 0; var96 < var10; ++var96) {
               double var46 = var6 + (double)var96 * var15 + this.zCoord;
               int var48 = (int)var46;
               if (var46 < (double)var48) {
                  --var48;
               }

               int var49 = var48 & 255;
               var46 -= (double)var48;
               double var50 = var46 * var46 * var46 * (var46 * (var46 * (double)6.0F - (double)15.0F) + (double)10.0F);

               for(int var52 = 0; var52 < var9; ++var52) {
                  double var53 = var4 + (double)var52 * var13 + this.yCoord;
                  int var55 = (int)var53;
                  if (var53 < (double)var55) {
                     --var55;
                  }

                  int var56 = var55 & 255;
                  var53 -= (double)var55;
                  double var57 = var53 * var53 * var53 * (var53 * (var53 * (double)6.0F - (double)15.0F) + (double)10.0F);
                  if (var52 == 0 || var56 != var72) {
                     var72 = var56;
                     var74 = this.permutations[var94] + var56;
                     var25 = this.permutations[var74] + var49;
                     var78 = this.permutations[var74 + 1] + var49;
                     var27 = this.permutations[var94 + 1] + var56;
                     var81 = this.permutations[var27] + var49;
                     var83 = this.permutations[var27 + 1] + var49;
                     var30 = this.lerp(var95, this.grad(this.permutations[var25], var91, var53, var46), this.grad(this.permutations[var81], var91 - (double)1.0F, var53, var46));
                     var86 = this.lerp(var95, this.grad(this.permutations[var78], var91, var53 - (double)1.0F, var46), this.grad(this.permutations[var83], var91 - (double)1.0F, var53 - (double)1.0F, var46));
                     var87 = this.lerp(var95, this.grad(this.permutations[var25 + 1], var91, var53, var46 - (double)1.0F), this.grad(this.permutations[var81 + 1], var91 - (double)1.0F, var53, var46 - (double)1.0F));
                     var88 = this.lerp(var95, this.grad(this.permutations[var78 + 1], var91, var53 - (double)1.0F, var46 - (double)1.0F), this.grad(this.permutations[var83 + 1], var91 - (double)1.0F, var53 - (double)1.0F, var46 - (double)1.0F));
                  }

                  double var59 = this.lerp(var57, var30, var86);
                  double var61 = this.lerp(var57, var87, var88);
                  double var63 = this.lerp(var50, var59, var61);
                  int var65 = var67++;
                  var1[var65] += var63 * var69;
               }
            }
         }
      }

   }
}
