package net.minecraft.world.gen.layer;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.ChunkProviderSettings$Factory;

public class GenLayerBiome extends GenLayer {
   public BiomeGenBase[] d;
   public BiomeGenBase[] j;
   public BiomeGenBase[] F;
   public BiomeGenBase[] X;
   public final ChunkProviderSettings C;

   public GenLayerBiome(long var1, GenLayer var3, WorldType var4, String var5) {
      super(var1);
      this.d = new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.desert, BiomeGenBase.desert, BiomeGenBase.F3, BiomeGenBase.F3, BiomeGenBase.plains};
      this.j = new BiomeGenBase[]{BiomeGenBase.o, BiomeGenBase.F, BiomeGenBase.FY, BiomeGenBase.plains, BiomeGenBase.N, BiomeGenBase.swampland};
      this.F = new BiomeGenBase[]{BiomeGenBase.o, BiomeGenBase.FY, BiomeGenBase.Ft, BiomeGenBase.plains};
      this.X = new BiomeGenBase[]{BiomeGenBase.icePlains, BiomeGenBase.icePlains, BiomeGenBase.icePlains, BiomeGenBase.R};
      this.parent = var3;
      if (var4 == WorldType.DEFAULT_1_1) {
         this.d = new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.o, BiomeGenBase.FY, BiomeGenBase.swampland, BiomeGenBase.plains, BiomeGenBase.Ft};
         this.C = null;
      } else if (var4 == WorldType.CUSTOMIZED) {
         this.C = ChunkProviderSettings$Factory.jsonToFactory(var5).g();
      } else {
         this.C = null;
      }
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1, var2, var3, var4);
      int[] var7 = IntCache.getIntCache(var3 * var4);
      int var8 = 0;
      if (var8 < var4) {
         int var9 = 0;
         if (var9 < var3) {
            this.initChunkSeed((long)(var9 + var1), (long)(var8 + var2));
            int var10 = var6[var9 + var8 * var3];
            int var11 = (var10 & 3840) >> 8;
            var10 &= -3841;
            if (this.C != null && this.C.fixedBiome >= 0) {
               var7[var9 + var8 * var3] = this.C.fixedBiome;
            }

            if (m(var10)) {
               var7[var9 + var8 * var3] = var10;
            }

            if (var10 == BiomeGenBase.mushroomIsland.biomeID) {
               var7[var9 + var8 * var3] = var10;
            }

            if (var10 == 1) {
               if (var11 > 0) {
                  if (this.nextInt(3) == 0) {
                     var7[var9 + var8 * var3] = BiomeGenBase.mesaPlateau.biomeID;
                  }

                  var7[var9 + var8 * var3] = BiomeGenBase.mesaPlateau_F.biomeID;
               }

               var7[var9 + var8 * var3] = this.d[this.nextInt(this.d.length)].biomeID;
            }

            if (var10 == 2) {
               if (var11 > 0) {
                  var7[var9 + var8 * var3] = BiomeGenBase.jungle.biomeID;
               }

               var7[var9 + var8 * var3] = this.j[this.nextInt(this.j.length)].biomeID;
            }

            if (var10 == 3) {
               if (var11 > 0) {
                  var7[var9 + var8 * var3] = BiomeGenBase.megaTaiga.biomeID;
               }

               var7[var9 + var8 * var3] = this.F[this.nextInt(this.F.length)].biomeID;
            }

            if (var10 == 4) {
               var7[var9 + var8 * var3] = this.X[this.nextInt(this.X.length)].biomeID;
            }

            var7[var9 + var8 * var3] = BiomeGenBase.mushroomIsland.biomeID;
            ++var9;
         }

         ++var8;
      }

      return var7;
   }
}
