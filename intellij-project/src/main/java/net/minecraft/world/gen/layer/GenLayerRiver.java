package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerRiver extends GenLayer {
   public GenLayerRiver(long var1, GenLayer var3) {
      super(var1);
      super.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int var6 = var1 - 1;
      int var7 = var2 - 1;
      int var8 = var3 + 2;
      int var9 = var4 + 2;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int[] var11 = IntCache.getIntCache(var3 * var4);
      int var12 = 0;
      if (var12 < var4) {
         int var13 = 0;
         if (var13 < var3) {
            int var14 = this.D(var10[var13 + 0 + (var12 + 1) * var8]);
            int var15 = this.D(var10[var13 + 2 + (var12 + 1) * var8]);
            int var16 = this.D(var10[var13 + 1 + (var12 + 0) * var8]);
            int var17 = this.D(var10[var13 + 1 + (var12 + 2) * var8]);
            int var18 = this.D(var10[var13 + 1 + (var12 + 1) * var8]);
            if (var18 == var14 && var18 == var16 && var18 == var15 && var18 == var17) {
               var11[var13 + var12 * var3] = -1;
            }

            var11[var13 + var12 * var3] = BiomeGenBase.river.biomeID;
            ++var13;
         }

         ++var12;
      }

      return var11;
   }

   public int D(int var1) {
      return var1 >= 2 ? 2 + (var1 & 1) : var1;
   }
}
