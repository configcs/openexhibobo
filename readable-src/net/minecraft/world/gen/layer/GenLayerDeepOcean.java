package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerDeepOcean extends GenLayer {
   public GenLayerDeepOcean(long var1, GenLayer var3) {
      super(var1);
      this.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int var6 = var1 - 1;
      int var7 = var2 - 1;
      int var8 = var3 + 2;
      int var9 = var4 + 2;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int[] var11 = IntCache.getIntCache(var3 * var4);

      for(int var12 = 0; var12 < var4; ++var12) {
         for(int var13 = 0; var13 < var3; ++var13) {
            int var14 = var10[var13 + 1 + (var12 + 1 - 1) * (var3 + 2)];
            int var15 = var10[var13 + 1 + 1 + (var12 + 1) * (var3 + 2)];
            int var16 = var10[var13 + 1 - 1 + (var12 + 1) * (var3 + 2)];
            int var17 = var10[var13 + 1 + (var12 + 1 + 1) * (var3 + 2)];
            int var18 = var10[var13 + 1 + (var12 + 1) * var8];
            int var19 = 0;
            if (var14 == 0) {
               ++var19;
            }

            if (var15 == 0) {
               ++var19;
            }

            if (var16 == 0) {
               ++var19;
            }

            if (var17 == 0) {
               ++var19;
            }

            if (var18 == 0 && var19 > 3) {
               var11[var13 + var12 * var3] = BiomeGenBase.deepOcean.biomeID;
            } else {
               var11[var13 + var12 * var3] = var18;
            }
         }
      }

      return var11;
   }
}
