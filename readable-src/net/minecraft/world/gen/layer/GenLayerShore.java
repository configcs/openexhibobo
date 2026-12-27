package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenJungle;
import net.minecraft.world.biome.BiomeGenMesa;

public class GenLayerShore extends GenLayer {
   public GenLayerShore(long var1, GenLayer var3) {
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
            BiomeGenBase var11 = BiomeGenBase.getBiome(var10);
            if (var10 == BiomeGenBase.mushroomIsland.biomeID) {
               int var12 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
               int var13 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
               int var14 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
               int var15 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
               if (var12 != BiomeGenBase.ocean.biomeID && var13 != BiomeGenBase.ocean.biomeID && var14 != BiomeGenBase.ocean.biomeID && var15 != BiomeGenBase.ocean.biomeID) {
                  var7[var9 + var8 * var3] = var10;
               }

               var7[var9 + var8 * var3] = BiomeGenBase.mushroomIslandShore.biomeID;
            }

            if (var11 != null && var11.getBiomeClass() == BiomeGenJungle.class) {
               int var18 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
               int var21 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
               int var24 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
               int var27 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
               if (this.a(var18) && this.a(var21) && this.a(var24) && this.a(var27)) {
                  if (!m(var18) && !m(var21) && !m(var24) && !m(var27)) {
                     var7[var9 + var8 * var3] = var10;
                  }

                  var7[var9 + var8 * var3] = BiomeGenBase.n.biomeID;
               }

               var7[var9 + var8 * var3] = BiomeGenBase.m.biomeID;
            }

            if (var10 != BiomeGenBase.FY.biomeID && var10 != BiomeGenBase.FT.biomeID && var10 != BiomeGenBase.FE.biomeID) {
               if (var11 != null && var11.isSnowyBiome()) {
                  this.F(var6, var7, var9, var8, var3, var10, BiomeGenBase.k.biomeID);
               }

               if (var10 != BiomeGenBase.mesa.biomeID && var10 != BiomeGenBase.mesaPlateau_F.biomeID) {
                  if (var10 != BiomeGenBase.ocean.biomeID && var10 != BiomeGenBase.deepOcean.biomeID && var10 != BiomeGenBase.river.biomeID && var10 != BiomeGenBase.swampland.biomeID) {
                     int var19 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
                     int var22 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
                     int var25 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
                     int var28 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
                     if (!m(var19) && !m(var22) && !m(var25) && !m(var28)) {
                        var7[var9 + var8 * var3] = var10;
                     }

                     var7[var9 + var8 * var3] = BiomeGenBase.n.biomeID;
                  }

                  var7[var9 + var8 * var3] = var10;
               }

               int var20 = var6[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
               int var23 = var6[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
               int var26 = var6[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
               int var29 = var6[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
               if (!m(var20) && !m(var23) && !m(var26) && !m(var29)) {
                  if (this.X(var20) && this.X(var23) && this.X(var26) && this.X(var29)) {
                     var7[var9 + var8 * var3] = var10;
                  }

                  var7[var9 + var8 * var3] = BiomeGenBase.desert.biomeID;
               }

               var7[var9 + var8 * var3] = var10;
            }

            this.F(var6, var7, var9, var8, var3, var10, BiomeGenBase.t.biomeID);
            ++var9;
         }

         ++var8;
      }

      return var7;
   }

   public void F(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7) {
      if (m(var6)) {
         var2[var3 + var4 * var5] = var6;
      }

      int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
      int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
      int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
      int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
      if (!m(var9) && !m(var10) && !m(var11) && !m(var12)) {
         var2[var3 + var4 * var5] = var6;
      }

      var2[var3 + var4 * var5] = var7;
   }

   public boolean a(int var1) {
      return BiomeGenBase.getBiome(var1) != null && BiomeGenBase.getBiome(var1).getBiomeClass() == BiomeGenJungle.class ? true : var1 == BiomeGenBase.m.biomeID || var1 == BiomeGenBase.jungle.biomeID || var1 == BiomeGenBase.jungleHills.biomeID || var1 == BiomeGenBase.o.biomeID || var1 == BiomeGenBase.Ft.biomeID || m(var1);
   }

   public boolean X(int var1) {
      return BiomeGenBase.getBiome(var1) instanceof BiomeGenMesa;
   }
}
