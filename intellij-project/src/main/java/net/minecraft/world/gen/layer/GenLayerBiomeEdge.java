package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase$TempCategory;

public class GenLayerBiomeEdge extends GenLayer {
   public GenLayerBiomeEdge(long var1, GenLayer var3) {
      super(var1);
      this.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
      int[] var7 = IntCache.getIntCache(var3 * var4);

      for(int var8 = 0; var8 < var4; ++var8) {
         for(int var9 = 0; var9 < var3; ++var9) {
            this.initChunkSeed((long)(var9 + var1), (long)(var8 + var2));
            int var10 = var6[var9 + 1 + (var8 + 1) * (var3 + 2)];
            if (!this.replaceBiomeEdgeIfNecessary(var6, var7, var9, var8, var3, var10, BiomeGenBase.FY.biomeID, BiomeGenBase.FE.biomeID) && !this.A(var6, var7, var9, var8, var3, var10, BiomeGenBase.mesaPlateau_F.biomeID, BiomeGenBase.mesa.biomeID) && !this.A(var6, var7, var9, var8, var3, var10, BiomeGenBase.mesaPlateau.biomeID, BiomeGenBase.mesa.biomeID) && !this.A(var6, var7, var9, var8, var3, var10, BiomeGenBase.megaTaiga.biomeID, BiomeGenBase.Ft.biomeID)) {
               if (var10 == BiomeGenBase.desert.biomeID) {
                  int var11 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
                  int var12 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
                  int var13 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
                  int var14 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
                  if (var11 != BiomeGenBase.icePlains.biomeID && var12 != BiomeGenBase.icePlains.biomeID && var13 != BiomeGenBase.icePlains.biomeID && var14 != BiomeGenBase.icePlains.biomeID) {
                     var7[var9 + var8 * var3] = var10;
                  } else {
                     var7[var9 + var8 * var3] = BiomeGenBase.FT.biomeID;
                  }
               } else if (var10 == BiomeGenBase.swampland.biomeID) {
                  int var15 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
                  int var16 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
                  int var17 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
                  int var18 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
                  if (var15 != BiomeGenBase.desert.biomeID && var16 != BiomeGenBase.desert.biomeID && var17 != BiomeGenBase.desert.biomeID && var18 != BiomeGenBase.desert.biomeID && var15 != BiomeGenBase.R.biomeID && var16 != BiomeGenBase.R.biomeID && var17 != BiomeGenBase.R.biomeID && var18 != BiomeGenBase.R.biomeID && var15 != BiomeGenBase.icePlains.biomeID && var16 != BiomeGenBase.icePlains.biomeID && var17 != BiomeGenBase.icePlains.biomeID && var18 != BiomeGenBase.icePlains.biomeID) {
                     if (var15 != BiomeGenBase.jungle.biomeID && var18 != BiomeGenBase.jungle.biomeID && var16 != BiomeGenBase.jungle.biomeID && var17 != BiomeGenBase.jungle.biomeID) {
                        var7[var9 + var8 * var3] = var10;
                     } else {
                        var7[var9 + var8 * var3] = BiomeGenBase.m.biomeID;
                     }
                  } else {
                     var7[var9 + var8 * var3] = BiomeGenBase.plains.biomeID;
                  }
               } else {
                  var7[var9 + var8 * var3] = var10;
               }
            }
         }
      }

      return var7;
   }

   public boolean replaceBiomeEdgeIfNecessary(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      if (!biomesEqualOrMesaPlateau(var6, var7)) {
         return false;
      } else {
         int var10 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
         int var11 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
         int var12 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
         int var13 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
         if (this.canBiomesBeNeighbors(var10, var7) && this.canBiomesBeNeighbors(var11, var7) && this.canBiomesBeNeighbors(var12, var7) && this.canBiomesBeNeighbors(var13, var7)) {
            var2[var3 + var4 * var5] = var6;
         }

         var2[var3 + var4 * var5] = var8;
         return true;
      }
   }

   public boolean A(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      if (var6 != var7) {
         return false;
      } else {
         int var10 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
         int var11 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
         int var12 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
         int var13 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
         if (biomesEqualOrMesaPlateau(var10, var7) && biomesEqualOrMesaPlateau(var11, var7) && biomesEqualOrMesaPlateau(var12, var7) && biomesEqualOrMesaPlateau(var13, var7)) {
            var2[var3 + var4 * var5] = var6;
         }

         var2[var3 + var4 * var5] = var8;
         return true;
      }
   }

   public boolean canBiomesBeNeighbors(int var1, int var2) {
      if (biomesEqualOrMesaPlateau(var1, var2)) {
         return true;
      } else {
         BiomeGenBase var3 = BiomeGenBase.getBiome(var1);
         BiomeGenBase var4 = BiomeGenBase.getBiome(var2);
         if (var3 != null && var4 != null) {
            BiomeGenBase$TempCategory var5 = var3.getTempCategory();
            BiomeGenBase$TempCategory var6 = var4.getTempCategory();
            return var5 == var6 || var5 == BiomeGenBase$TempCategory.MEDIUM || var6 == BiomeGenBase$TempCategory.MEDIUM;
         } else {
            return false;
         }
      }
   }
}
