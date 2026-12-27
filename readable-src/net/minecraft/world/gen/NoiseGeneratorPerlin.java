package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorPerlin extends NoiseGenerator {
   public NoiseGeneratorSimplex[] t;
   public int J;

   public NoiseGeneratorPerlin(Random var1, int var2) {
      this.J = var2;
      this.t = new NoiseGeneratorSimplex[var2];

      for(int var3 = 0; var3 < var2; ++var3) {
         this.t[var3] = new NoiseGeneratorSimplex(var1);
      }

   }

   public double W(double var1, double var3) {
      double var6 = (double)0.0F;
      double var8 = (double)1.0F;

      for(int var10 = 0; var10 < this.J; ++var10) {
         var6 += this.t[var10].q(var1 * var8, var3 * var8) / var8;
         var8 /= (double)2.0F;
      }

      return var6;
   }

   public double[] G(double[] var1, double var2, double var4, int var6, int var7, double var8, double var10, double var12) {
      return this.W(var1, var2, var4, var6, var7, var8, var10, var12, (double)0.5F);
   }

   public double[] W(double[] var1, double var2, double var4, int var6, int var7, double var8, double var10, double var12, double var14) {
      if (var1 != null && var1.length >= var6 * var7) {
         for(int var17 = 0; var17 < var1.length; ++var17) {
            var1[var17] = (double)0.0F;
         }
      } else {
         var1 = new double[var6 * var7];
      }

      double var22 = (double)1.0F;
      double var19 = (double)1.0F;

      for(int var21 = 0; var21 < this.J; ++var21) {
         this.t[var21].s(var1, var2, var4, var6, var7, var8 * var19 * var22, var10 * var19 * var22, 0.55 / var22);
         var19 *= var12;
         var22 *= var14;
      }

      return var1;
   }
}
