package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.util.MathHelper;

public class NoiseGeneratorOctaves extends NoiseGenerator {
   public NoiseGeneratorImproved[] generatorCollection;
   public int octaves;

   public NoiseGeneratorOctaves(Random var1, int var2) {
      this.octaves = var2;
      this.generatorCollection = new NoiseGeneratorImproved[var2];

      for(int var4 = 0; var4 < var2; ++var4) {
         this.generatorCollection[var4] = new NoiseGeneratorImproved(var1);
      }

   }

   public double[] generateNoiseOctaves(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7, double var8, double var10, double var12) {
      if (var1 == null) {
         var1 = new double[var5 * var6 * var7];
      } else {
         for(int var15 = 0; var15 < var1.length; ++var15) {
            var1[var15] = (double)0.0F;
         }
      }

      double var28 = (double)1.0F;

      for(int var17 = 0; var17 < this.octaves; ++var17) {
         double var18 = (double)var2 * var28 * var8;
         double var20 = (double)var3 * var28 * var10;
         double var22 = (double)var4 * var28 * var12;
         long var24 = MathHelper.floor_double_long(var18);
         long var26 = MathHelper.floor_double_long(var22);
         var18 -= (double)var24;
         var22 -= (double)var26;
         var24 %= 16777216L;
         var26 %= 16777216L;
         var18 += (double)var24;
         var22 += (double)var26;
         this.generatorCollection[var17].populateNoiseArray(var1, var18, var20, var22, var5, var6, var7, var8 * var28, var10 * var28, var12 * var28, var28);
         var28 /= (double)2.0F;
      }

      return var1;
   }

   public double[] generateNoiseOctaves(double[] var1, int var2, int var3, int var4, int var5, double var6, double var8, double var10) {
      return this.generateNoiseOctaves(var1, var2, 10, var3, var4, 1, var5, var6, (double)1.0F, var8);
   }
}
