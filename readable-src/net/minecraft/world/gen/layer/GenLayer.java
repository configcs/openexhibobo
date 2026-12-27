package net.minecraft.world.gen.layer;

import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.ChunkProviderSettings$Factory;

public abstract class GenLayer {
   public long worldGenSeed;
   public GenLayer parent;
   public long chunkSeed;
   public long baseSeed;

   public static GenLayer[] initializeAllBiomeGenerators(long var0, WorldType var2, String var3) {
      GenLayerIsland var5 = new GenLayerIsland(1L);
      GenLayerFuzzyZoom var34 = new GenLayerFuzzyZoom(2000L, var5);
      GenLayerAddIsland var6 = new GenLayerAddIsland(1L, var34);
      GenLayerZoom var7 = new GenLayerZoom(2001L, var6);
      GenLayerAddIsland var8 = new GenLayerAddIsland(2L, var7);
      var8 = new GenLayerAddIsland(50L, var8);
      var8 = new GenLayerAddIsland(70L, var8);
      GenLayerRemoveTooMuchOcean var9 = new GenLayerRemoveTooMuchOcean(2L, var8);
      GenLayerAddSnow var10 = new GenLayerAddSnow(2L, var9);
      GenLayerAddIsland var11 = new GenLayerAddIsland(3L, var10);
      GenLayerEdge var12 = new GenLayerEdge(2L, var11, GenLayerEdge$Mode.COOL_WARM);
      var12 = new GenLayerEdge(2L, var12, GenLayerEdge$Mode.HEAT_ICE);
      var12 = new GenLayerEdge(3L, var12, GenLayerEdge$Mode.SPECIAL);
      GenLayerZoom var13 = new GenLayerZoom(2002L, var12);
      var13 = new GenLayerZoom(2003L, var13);
      GenLayerAddIsland var14 = new GenLayerAddIsland(4L, var13);
      GenLayerAddMushroomIsland var15 = new GenLayerAddMushroomIsland(5L, var14);
      GenLayerDeepOcean var16 = new GenLayerDeepOcean(4L, var15);
      GenLayer var17 = GenLayerZoom.magnify(1000L, var16, 0);
      Object var18 = null;
      int var19 = 4;
      int var20 = var19;
      if (var2 == WorldType.CUSTOMIZED && var3.length() > 0) {
         ChunkProviderSettings var40 = ChunkProviderSettings$Factory.jsonToFactory(var3).g();
         var19 = var40.biomeSize;
         var20 = var40.riverSize;
      }

      if (var2 == WorldType.LARGE_BIOMES) {
         var19 = 6;
      }

      GenLayer var21 = GenLayerZoom.magnify(1000L, var17, 0);
      GenLayerRiverInit var22 = new GenLayerRiverInit(100L, var21);
      GenLayerBiome var23 = new GenLayerBiome(200L, var17, var2, var3);
      GenLayer var24 = GenLayerZoom.magnify(1000L, var23, 2);
      GenLayerBiomeEdge var25 = new GenLayerBiomeEdge(1000L, var24);
      GenLayer var26 = GenLayerZoom.magnify(1000L, var22, 2);
      GenLayerHills var27 = new GenLayerHills(1000L, var25, var26);
      GenLayer var28 = GenLayerZoom.magnify(1000L, var22, 2);
      var28 = GenLayerZoom.magnify(1000L, var28, var20);
      GenLayerRiver var29 = new GenLayerRiver(1L, var28);
      GenLayerSmooth var30 = new GenLayerSmooth(1000L, var29);
      Object var41 = new GenLayerRareBiome(1001L, var27);

      for(int var31 = 0; var31 < var19; ++var31) {
         var41 = new GenLayerZoom((long)(1000 + var31), (GenLayer)var41);
         if (var31 == 0) {
            var41 = new GenLayerAddIsland(3L, (GenLayer)var41);
         }

         if (var31 == 1 || var19 == 1) {
            var41 = new GenLayerShore(1000L, (GenLayer)var41);
         }
      }

      GenLayerSmooth var43 = new GenLayerSmooth(1000L, (GenLayer)var41);
      GenLayerRiverMix var32 = new GenLayerRiverMix(100L, var43, var30);
      GenLayerVoronoiZoom var33 = new GenLayerVoronoiZoom(10L, var32);
      var32.initWorldGenSeed(var0);
      ((GenLayer)var33).initWorldGenSeed(var0);
      return new GenLayer[]{var32, var33, var32};
   }

   public GenLayer(long var1) {
      this.baseSeed = var1;
      this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
      this.baseSeed += var1;
      this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
      this.baseSeed += var1;
      this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
      this.baseSeed += var1;
   }

   public void initWorldGenSeed(long var1) {
      this.worldGenSeed = var1;
      if (this.parent != null) {
         this.parent.initWorldGenSeed(var1);
      }

      this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
      this.worldGenSeed += this.baseSeed;
      this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
      this.worldGenSeed += this.baseSeed;
      this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
      this.worldGenSeed += this.baseSeed;
   }

   public void initChunkSeed(long var1, long var3) {
      this.chunkSeed = this.worldGenSeed;
      this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
      this.chunkSeed += var1;
      this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
      this.chunkSeed += var3;
      this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
      this.chunkSeed += var1;
      this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
      this.chunkSeed += var3;
   }

   public int nextInt(int var1) {
      int var2 = (int)((this.chunkSeed >> 24) % (long)var1);
      if (var2 < 0) {
         var2 += var1;
      }

      this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
      this.chunkSeed += this.worldGenSeed;
      return var2;
   }

   public abstract int[] getInts(int var1, int var2, int var3, int var4);

   public static boolean biomesEqualOrMesaPlateau(int var0, int var1) {
      if (var0 == var1) {
         return true;
      } else if (var0 != BiomeGenBase.mesaPlateau_F.biomeID && var0 != BiomeGenBase.mesaPlateau.biomeID) {
         BiomeGenBase var2 = BiomeGenBase.getBiome(var0);
         BiomeGenBase var3 = BiomeGenBase.getBiome(var1);

         try {
            return var2 != null && var3 != null ? var2.isEqualTo(var3) : false;
         } catch (Throwable var7) {
            CrashReport var5 = CrashReport.makeCrashReport(var7, "Comparing biomes");
            CrashReportCategory var6 = var5.makeCategory("Biomes being compared");
            var6.addCrashSection("Biome A ID", var0);
            var6.addCrashSection("Biome B ID", var1);
            var6.addCrashSectionCallable("Biome A", new GenLayer$1(var2));
            var6.addCrashSectionCallable("Biome B", new GenLayer$2(var3));
            throw new ReportedException(var5);
         }
      } else {
         return var1 == BiomeGenBase.mesaPlateau_F.biomeID || var1 == BiomeGenBase.mesaPlateau.biomeID;
      }
   }

   public static boolean m(int var0) {
      return var0 == BiomeGenBase.ocean.biomeID || var0 == BiomeGenBase.deepOcean.biomeID || var0 == BiomeGenBase.X.biomeID;
   }

   public int selectRandom(int[] var1) {
      return var1[this.nextInt(var1.length)];
   }

   public int selectModeOrRandom(int var1, int var2, int var3, int var4) {
      return var2 == var3 && var3 == var4 ? var2 : (var1 == var2 && var1 == var3 ? var1 : (var1 == var2 && var1 == var4 ? var1 : (var1 == var3 && var1 == var4 ? var1 : (var1 == var2 && var3 != var4 ? var1 : (var1 == var3 && var2 != var4 ? var1 : (var1 == var4 && var2 != var3 ? var1 : (var2 == var3 && var1 != var4 ? var2 : (var2 == var4 && var1 != var3 ? var2 : (var3 == var4 && var1 != var2 ? var3 : this.selectRandom(new int[]{var1, var2, var3, var4}))))))))));
   }
}
