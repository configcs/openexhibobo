package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerRareBiome extends GenLayer {
   public GenLayerRareBiome(long var1, GenLayer var3) {
      super(var1);
      this.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
      int[] var7 = IntCache.getIntCache(var3 * var4);
      int var8 = 0;
      if (var8 < var4) {
         int var9 = 0;
         if (var9 < var3) {
            this.initChunkSeed((long)(var9 + var1), (long)(var8 + var2));
            int var10 = var6[var9 + 1 + (var8 + 1) * (var3 + 2)];
            if (this.nextInt(57) == 0) {
               if (var10 == BiomeGenBase.plains.biomeID) {
                  var7[var9 + var8 * var3] = BiomeGenBase.plains.biomeID + 128;
               }

               var7[var9 + var8 * var3] = var10;
            }

            var7[var9 + var8 * var3] = var10;
            ++var9;
         }

         ++var8;
      }

      return var7;
   }
}
