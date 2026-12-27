package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class WorldChunkManager {
   public GenLayer genBiomes;
   public GenLayer biomeIndexLayer;
   public BiomeCache biomeCache;
   public List biomesToSpawnIn;
   public String generatorOptions;

   public WorldChunkManager() {
      this.biomeCache = new BiomeCache(this);
      this.generatorOptions = "";
      this.biomesToSpawnIn = Lists.newArrayList();
      this.biomesToSpawnIn.add(BiomeGenBase.o);
      this.biomesToSpawnIn.add(BiomeGenBase.plains);
      this.biomesToSpawnIn.add(BiomeGenBase.Ft);
      this.biomesToSpawnIn.add(BiomeGenBase.A);
      this.biomesToSpawnIn.add(BiomeGenBase.F7);
      this.biomesToSpawnIn.add(BiomeGenBase.jungle);
      this.biomesToSpawnIn.add(BiomeGenBase.jungleHills);
   }

   public WorldChunkManager(long var1, WorldType var3, String var4) {
      this();
      this.generatorOptions = var4;
      GenLayer[] var5 = GenLayer.initializeAllBiomeGenerators(var1, var3, var4);
      this.genBiomes = var5[0];
      this.biomeIndexLayer = var5[1];
   }

   public WorldChunkManager(World var1) {
      this(var1.getTotalWorldTime(), var1.getWorldInfo().getTerrainType(), var1.getWorldInfo().getGeneratorOptions());
   }

   public List getBiomesToSpawnIn() {
      return this.biomesToSpawnIn;
   }

   public BiomeGenBase getBiomeGenerator(BlockPos var1) {
      return this.getBiomeGenerator(var1, (BiomeGenBase)null);
   }

   public BiomeGenBase getBiomeGenerator(BlockPos var1, BiomeGenBase var2) {
      return this.biomeCache.W(var1.getX(), var1.getZ(), var2);
   }

   public float[] getRainfall(float[] var1, int var2, int var3, int var4, int var5) {
      IntCache.resetIntCache();
      if (var1 == null || var1.length < var4 * var5) {
         var1 = new float[var4 * var5];
      }

      int[] var7 = this.biomeIndexLayer.getInts(var2, var3, var4, var5);

      for(int var8 = 0; var8 < var4 * var5; ++var8) {
         try {
            float var9 = (float)BiomeGenBase.getBiomeFromBiomeList(var7[var8], BiomeGenBase.u).getIntRainfall() / 65536.0F;
            if (var9 > 1.0F) {
               var9 = 1.0F;
            }

            var1[var8] = var9;
         } catch (Throwable var12) {
            CrashReport var10 = CrashReport.makeCrashReport(var12, "Invalid Biome id");
            CrashReportCategory var11 = var10.makeCategory("DownfallBlock");
            var11.addCrashSection("biome id", var8);
            var11.addCrashSection("downfalls[] size", var1.length);
            var11.addCrashSection("x", var2);
            var11.addCrashSection("z", var3);
            var11.addCrashSection("w", var4);
            var11.addCrashSection("h", var5);
            throw new ReportedException(var10);
         }
      }

      return var1;
   }

   public float getTemperatureAtHeight(float var1, int var2) {
      return var1;
   }

   public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] var1, int var2, int var3, int var4, int var5) {
      IntCache.resetIntCache();
      if (var1 == null || var1.length < var4 * var5) {
         var1 = new BiomeGenBase[var4 * var5];
      }

      int[] var7 = this.genBiomes.getInts(var2, var3, var4, var5);

      try {
         for(int var8 = 0; var8 < var4 * var5; ++var8) {
            var1[var8] = BiomeGenBase.getBiomeFromBiomeList(var7[var8], BiomeGenBase.u);
         }

         return var1;
      } catch (Throwable var11) {
         CrashReport var9 = CrashReport.makeCrashReport(var11, "Invalid Biome id");
         CrashReportCategory var10 = var9.makeCategory("RawBiomeBlock");
         var10.addCrashSection("biomes[] size", var1.length);
         var10.addCrashSection("x", var2);
         var10.addCrashSection("z", var3);
         var10.addCrashSection("w", var4);
         var10.addCrashSection("h", var5);
         throw new ReportedException(var9);
      }
   }

   public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] var1, int var2, int var3, int var4, int var5) {
      return this.getBiomeGenAt(var1, var2, var3, var4, var5, true);
   }

   public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] var1, int var2, int var3, int var4, int var5, boolean var6) {
      IntCache.resetIntCache();
      if (var1 == null || var1.length < var4 * var5) {
         var1 = new BiomeGenBase[var4 * var5];
      }

      if (var6 && var4 == 16 && var5 == 16 && (var2 & 15) == 0 && (var3 & 15) == 0) {
         BiomeGenBase[] var10 = this.biomeCache.getCachedBiomes(var2, var3);
         System.arraycopy(var10, 0, var1, 0, var4 * var5);
         return var1;
      } else {
         int[] var8 = this.biomeIndexLayer.getInts(var2, var3, var4, var5);

         for(int var9 = 0; var9 < var4 * var5; ++var9) {
            var1[var9] = BiomeGenBase.getBiomeFromBiomeList(var8[var9], BiomeGenBase.u);
         }

         return var1;
      }
   }

   public boolean areBiomesViable(int var1, int var2, int var3, List var4) {
      IntCache.resetIntCache();
      int var6 = var1 - var3 >> 2;
      int var7 = var2 - var3 >> 2;
      int var8 = var1 + var3 >> 2;
      int var9 = var2 + var3 >> 2;
      int var10 = var8 - var6 + 1;
      int var11 = var9 - var7 + 1;
      int[] var12 = this.genBiomes.getInts(var6, var7, var10, var11);

      try {
         for(int var13 = 0; var13 < var10 * var11; ++var13) {
            BiomeGenBase var17 = BiomeGenBase.getBiome(var12[var13]);
            if (!var4.contains(var17)) {
               return false;
            }
         }

         return true;
      } catch (Throwable var16) {
         CrashReport var14 = CrashReport.makeCrashReport(var16, "Invalid Biome id");
         CrashReportCategory var15 = var14.makeCategory("Layer");
         var15.addCrashSection("Layer", this.genBiomes.toString());
         var15.addCrashSection("x", var1);
         var15.addCrashSection("z", var2);
         var15.addCrashSection("radius", var3);
         var15.addCrashSection("allowed", var4);
         throw new ReportedException(var14);
      }
   }

   public BlockPos findBiomePosition(int var1, int var2, int var3, List var4, Random var5) {
      IntCache.resetIntCache();
      int var7 = var1 - var3 >> 2;
      int var8 = var2 - var3 >> 2;
      int var9 = var1 + var3 >> 2;
      int var10 = var2 + var3 >> 2;
      int var11 = var9 - var7 + 1;
      int var12 = var10 - var8 + 1;
      int[] var13 = this.genBiomes.getInts(var7, var8, var11, var12);
      BlockPos var14 = null;
      int var15 = 0;

      for(int var16 = 0; var16 < var11 * var12; ++var16) {
         int var17 = var7 + var16 % var11 << 2;
         int var18 = var8 + var16 / var11 << 2;
         BiomeGenBase var19 = BiomeGenBase.getBiome(var13[var16]);
         if (var4.contains(var19) && (var14 == null || var5.nextInt(var15 + 1) == 0)) {
            var14 = new BlockPos(var17, 0, var18);
            ++var15;
         }
      }

      return var14;
   }

   public void cleanupCache() {
      this.biomeCache.cleanupCache();
   }
}
