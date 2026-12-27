package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GenLayerHills extends GenLayer {
   public static final Logger logger = LogManager.getLogger();
   public GenLayer a;
   public static final String c = "old! ";

   public GenLayerHills(long var1, GenLayer var3, GenLayer var4) {
      super(var1);
      this.parent = var3;
      this.a = var4;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
      int[] var7 = this.a.getInts(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
      int[] var8 = IntCache.getIntCache(var3 * var4);
      int var9 = 0;
      if (var9 < var4) {
         int var10 = 0;
         if (var10 < var3) {
            this.initChunkSeed((long)(var10 + var1), (long)(var9 + var2));
            int var11 = var6[var10 + 1 + (var9 + 1) * (var3 + 2)];
            int var12 = var7[var10 + 1 + (var9 + 1) * (var3 + 2)];
            boolean var13 = (var12 - 2) % 29 == 0;
            if (var11 > 255) {
               logger.debug("old! " + var11);
            }

            if (var11 != 0 && var12 >= 2 && (var12 - 2) % 29 == 1 && var11 < 128) {
               if (BiomeGenBase.getBiome(var11 + 128) != null) {
                  var8[var10 + var9 * var3] = var11 + 128;
               }

               var8[var10 + var9 * var3] = var11;
            }

            if (this.nextInt(3) != 0 && !var13) {
               var8[var10 + var9 * var3] = var11;
            }

            int var14 = var11;
            if (var11 == BiomeGenBase.desert.biomeID) {
               var14 = BiomeGenBase.desertHills.biomeID;
            }

            if (var11 == BiomeGenBase.o.biomeID) {
               var14 = BiomeGenBase.F7.biomeID;
            }

            if (var11 == BiomeGenBase.N.biomeID) {
               var14 = BiomeGenBase.F0.biomeID;
            }

            if (var11 == BiomeGenBase.F.biomeID) {
               var14 = BiomeGenBase.plains.biomeID;
            }

            if (var11 == BiomeGenBase.Ft.biomeID) {
               var14 = BiomeGenBase.A.biomeID;
            }

            if (var11 == BiomeGenBase.megaTaiga.biomeID) {
               var14 = BiomeGenBase.FZ.biomeID;
            }

            if (var11 == BiomeGenBase.R.biomeID) {
               var14 = BiomeGenBase.L.biomeID;
            }

            if (var11 == BiomeGenBase.plains.biomeID) {
               if (this.nextInt(3) == 0) {
                  var14 = BiomeGenBase.F7.biomeID;
               }

               var14 = BiomeGenBase.o.biomeID;
            }

            if (var11 == BiomeGenBase.icePlains.biomeID) {
               var14 = BiomeGenBase.l.biomeID;
            }

            if (var11 == BiomeGenBase.jungle.biomeID) {
               var14 = BiomeGenBase.jungleHills.biomeID;
            }

            if (var11 == BiomeGenBase.ocean.biomeID) {
               var14 = BiomeGenBase.deepOcean.biomeID;
            }

            if (var11 == BiomeGenBase.FY.biomeID) {
               var14 = BiomeGenBase.FT.biomeID;
            }

            if (var11 == BiomeGenBase.F3.biomeID) {
               var14 = BiomeGenBase.O.biomeID;
            }

            if (biomesEqualOrMesaPlateau(var11, BiomeGenBase.mesaPlateau_F.biomeID)) {
               var14 = BiomeGenBase.mesa.biomeID;
            }

            if (var11 == BiomeGenBase.deepOcean.biomeID && this.nextInt(3) == 0) {
               int var15 = this.nextInt(2);
               if (var15 == 0) {
                  var14 = BiomeGenBase.plains.biomeID;
               }

               var14 = BiomeGenBase.o.biomeID;
            }

            if (var13 && var14 != var11) {
               if (BiomeGenBase.getBiome(var14 + 128) != null) {
                  var14 += 128;
               }

               var14 = var11;
            }

            if (var14 == var11) {
               var8[var10 + var9 * var3] = var11;
            }

            int var25 = var6[var10 + 1 + (var9 + 1 - 1) * (var3 + 2)];
            int var16 = var6[var10 + 1 + 1 + (var9 + 1) * (var3 + 2)];
            int var17 = var6[var10 + 1 - 1 + (var9 + 1) * (var3 + 2)];
            int var18 = var6[var10 + 1 + (var9 + 1 + 1) * (var3 + 2)];
            int var19 = 0;
            if (biomesEqualOrMesaPlateau(var25, var11)) {
               ++var19;
            }

            if (biomesEqualOrMesaPlateau(var16, var11)) {
               ++var19;
            }

            if (biomesEqualOrMesaPlateau(var17, var11)) {
               ++var19;
            }

            if (biomesEqualOrMesaPlateau(var18, var11)) {
               ++var19;
            }

            if (var19 >= 3) {
               var8[var10 + var9 * var3] = var14;
            }

            var8[var10 + var9 * var3] = var11;
            ++var10;
         }

         ++var9;
      }

      return var8;
   }
}
