package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerRiverMix extends GenLayer {
   public GenLayer biomePatternGeneratorChain;
   public GenLayer riverPatternGeneratorChain;

   public GenLayerRiverMix(long var1, GenLayer var3, GenLayer var4) {
      super(var1);
      this.biomePatternGeneratorChain = var3;
      this.riverPatternGeneratorChain = var4;
   }

   public void initWorldGenSeed(long var1) {
      this.biomePatternGeneratorChain.initWorldGenSeed(var1);
      this.riverPatternGeneratorChain.initWorldGenSeed(var1);
      super.initWorldGenSeed(var1);
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.biomePatternGeneratorChain.getInts(var1, var2, var3, var4);
      int[] var7 = this.riverPatternGeneratorChain.getInts(var1, var2, var3, var4);
      int[] var8 = IntCache.getIntCache(var3 * var4);
      int var9 = 0;
      if (var9 < var3 * var4) {
         if (var6[var9] != BiomeGenBase.ocean.biomeID && var6[var9] != BiomeGenBase.deepOcean.biomeID) {
            if (var7[var9] == BiomeGenBase.river.biomeID) {
               if (var6[var9] == BiomeGenBase.icePlains.biomeID) {
                  var8[var9] = BiomeGenBase.frozenRiver.biomeID;
               }

               if (var6[var9] != BiomeGenBase.mushroomIsland.biomeID && var6[var9] != BiomeGenBase.mushroomIslandShore.biomeID) {
                  var8[var9] = var7[var9] & 255;
               }

               var8[var9] = BiomeGenBase.mushroomIslandShore.biomeID;
            }

            var8[var9] = var6[var9];
         }

         var8[var9] = var6[var9];
         ++var9;
      }

      return var8;
   }
}
