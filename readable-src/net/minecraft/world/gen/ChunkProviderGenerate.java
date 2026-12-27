package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;

public class ChunkProviderGenerate implements IChunkProvider {
   public Random rand;
   public NoiseGeneratorOctaves D;
   public NoiseGeneratorOctaves M;
   public NoiseGeneratorOctaves a;
   public NoiseGeneratorPerlin B;
   public NoiseGeneratorOctaves r;
   public NoiseGeneratorOctaves E;
   public NoiseGeneratorOctaves G;
   public World worldObj;
   public final boolean mapFeaturesEnabled;
   public WorldType K;
   public final double[] w;
   public final float[] parabolicField;
   public ChunkProviderSettings settings;
   public Block oceanBlockTmpl;
   public double[] stoneNoise;
   public MapGenBase X;
   public MapGenStronghold strongholdGenerator;
   public MapGenVillage villageGenerator;
   public MapGenMineshaft mineshaftGenerator;
   public MapGenScatteredFeature scatteredFeatureGenerator;
   public MapGenBase b;
   public StructureOceanMonument oceanMonumentGenerator;
   public BiomeGenBase[] biomesForGeneration;
   double[] v;
   double[] y;
   double[] q;
   double[] C;

   public ChunkProviderGenerate(World var1, long var2, boolean var4, String var5) {
      this.oceanBlockTmpl = Blocks.water;
      this.stoneNoise = new double[256];
      this.X = new MapGenCaves();
      this.strongholdGenerator = new MapGenStronghold();
      this.villageGenerator = new MapGenVillage();
      this.mineshaftGenerator = new MapGenMineshaft();
      this.scatteredFeatureGenerator = new MapGenScatteredFeature();
      this.b = new MapGenRavine();
      this.oceanMonumentGenerator = new StructureOceanMonument();
      this.worldObj = var1;
      this.mapFeaturesEnabled = var4;
      this.K = var1.getWorldInfo().getTerrainType();
      this.rand = new Random(var2);
      this.D = new NoiseGeneratorOctaves(this.rand, 16);
      this.M = new NoiseGeneratorOctaves(this.rand, 16);
      this.a = new NoiseGeneratorOctaves(this.rand, 8);
      this.B = new NoiseGeneratorPerlin(this.rand, 4);
      this.r = new NoiseGeneratorOctaves(this.rand, 10);
      this.E = new NoiseGeneratorOctaves(this.rand, 16);
      this.G = new NoiseGeneratorOctaves(this.rand, 8);
      this.w = new double[825];
      this.parabolicField = new float[25];

      for(int var7 = -2; var7 <= 2; ++var7) {
         for(int var8 = -2; var8 <= 2; ++var8) {
            float var9 = 10.0F / MathHelper.sqrt_float((float)(var7 * var7 + var8 * var8) + 0.2F);
            this.parabolicField[var7 + 2 + (var8 + 2) * 5] = var9;
         }
      }

      if (var5 != null) {
         this.settings = ChunkProviderSettings$Factory.jsonToFactory(var5).g();
         this.oceanBlockTmpl = this.settings.useLavaOceans ? Blocks.lava : Blocks.water;
         var1.v(this.settings.seaLevel);
      }

   }

   public void setBlocksInChunk(int var1, int var2, ChunkPrimer var3) {
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, var1 * 4 - 2, var2 * 4 - 2, 10, 10);
      this.V(var1 * 4, 0, var2 * 4);

      for(int var5 = 0; var5 < 4; ++var5) {
         int var6 = var5 * 5;
         int var7 = (var5 + 1) * 5;

         for(int var8 = 0; var8 < 4; ++var8) {
            int var9 = (var6 + var8) * 33;
            int var10 = (var6 + var8 + 1) * 33;
            int var11 = (var7 + var8) * 33;
            int var12 = (var7 + var8 + 1) * 33;

            for(int var13 = 0; var13 < 32; ++var13) {
               double var14 = (double)0.125F;
               double var16 = this.w[var9 + var13];
               double var18 = this.w[var10 + var13];
               double var20 = this.w[var11 + var13];
               double var22 = this.w[var12 + var13];
               double var24 = (this.w[var9 + var13 + 1] - var16) * var14;
               double var26 = (this.w[var10 + var13 + 1] - var18) * var14;
               double var28 = (this.w[var11 + var13 + 1] - var20) * var14;
               double var30 = (this.w[var12 + var13 + 1] - var22) * var14;

               for(int var32 = 0; var32 < 8; ++var32) {
                  double var33 = (double)0.25F;
                  double var35 = var16;
                  double var37 = var18;
                  double var39 = (var20 - var16) * var33;
                  double var41 = (var22 - var18) * var33;

                  for(int var43 = 0; var43 < 4; ++var43) {
                     double var44 = (double)0.25F;
                     double var46 = (var37 - var35) * var44;
                     double var48 = var35 - var46;

                     for(int var50 = 0; var50 < 4; ++var50) {
                        if ((var48 += var46) > (double)0.0F) {
                           var3.setBlockState(var5 * 4 + var43, var13 * 8 + var32, var8 * 4 + var50, Blocks.stone.getDefaultState());
                        } else if (var13 * 8 + var32 < this.settings.seaLevel) {
                           var3.setBlockState(var5 * 4 + var43, var13 * 8 + var32, var8 * 4 + var50, this.oceanBlockTmpl.getDefaultState());
                        }
                     }

                     var35 += var39;
                     var37 += var41;
                  }

                  var16 += var24;
                  var18 += var26;
                  var20 += var28;
                  var22 += var30;
               }
            }
         }
      }

   }

   public void replaceBlocksForBiome(int var1, int var2, ChunkPrimer var3, BiomeGenBase[] var4) {
      double var6 = (double)0.03125F;
      this.stoneNoise = this.B.G(this.stoneNoise, (double)(var1 * 16), (double)(var2 * 16), 16, 16, var6 * (double)2.0F, var6 * (double)2.0F, (double)1.0F);

      for(int var8 = 0; var8 < 16; ++var8) {
         for(int var9 = 0; var9 < 16; ++var9) {
            BiomeGenBase var10 = var4[var9 + var8 * 16];
            var10.genTerrainBlocks(this.worldObj, this.rand, var3, var1 * 16 + var8, var2 * 16 + var9, this.stoneNoise[var9 + var8 * 16]);
         }
      }

   }

   public Chunk provideChunk(int var1, int var2) {
      this.rand.setSeed((long)var1 * 341873128712L + (long)var2 * 132897987541L);
      ChunkPrimer var4 = new ChunkPrimer();
      this.setBlocksInChunk(var1, var2, var4);
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, var1 * 16, var2 * 16, 16, 16);
      this.replaceBlocksForBiome(var1, var2, var4, this.biomesForGeneration);
      if (this.settings.M3) {
         this.X.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useRavines) {
         this.b.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         this.villageGenerator.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generate(this, this.worldObj, var1, var2, var4);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generate(this, this.worldObj, var1, var2, var4);
      }

      Chunk var5 = new Chunk(this.worldObj, var4, var1, var2);
      byte[] var6 = var5.getBiomeArray();

      for(int var7 = 0; var7 < var6.length; ++var7) {
         var6[var7] = (byte)this.biomesForGeneration[var7].biomeID;
      }

      var5.generateSkylightMap();
      return var5;
   }

   public void V(int var1, int var2, int var3) {
      this.C = this.E.generateNoiseOctaves(this.C, var1, var3, 5, 5, (double)this.settings.depthNoiseScaleX, (double)this.settings.depthNoiseScaleZ, (double)this.settings.depthNoiseScaleExponent);
      float var5 = this.settings.coordinateScale;
      float var6 = this.settings.z;
      this.v = this.a.generateNoiseOctaves(this.v, var1, var2, var3, 5, 33, 5, (double)(var5 / this.settings.mainNoiseScaleX), (double)(var6 / this.settings.mainNoiseScaleY), (double)(var5 / this.settings.mainNoiseScaleZ));
      this.y = this.D.generateNoiseOctaves(this.y, var1, var2, var3, 5, 33, 5, (double)var5, (double)var6, (double)var5);
      this.q = this.M.generateNoiseOctaves(this.q, var1, var2, var3, 5, 33, 5, (double)var5, (double)var6, (double)var5);
      var3 = 0;
      var1 = 0;
      int var7 = 0;
      int var8 = 0;

      for(int var9 = 0; var9 < 5; ++var9) {
         for(int var10 = 0; var10 < 5; ++var10) {
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = 0.0F;
            byte var14 = 2;
            BiomeGenBase var15 = this.biomesForGeneration[var9 + 2 + (var10 + 2) * 10];

            for(int var16 = -var14; var16 <= var14; ++var16) {
               for(int var17 = -var14; var17 <= var14; ++var17) {
                  BiomeGenBase var18 = this.biomesForGeneration[var9 + var16 + 2 + (var10 + var17 + 2) * 10];
                  float var19 = this.settings.biomeDepthOffset + var18.minHeight * this.settings.a;
                  float var20 = this.settings.biomeScaleOffset + var18.maxHeight * this.settings.biomeScaleWeight;
                  if (this.K == WorldType.E && var19 > 0.0F) {
                     var19 = 1.0F + var19 * 2.0F;
                     var20 = 1.0F + var20 * 4.0F;
                  }

                  float var21 = this.parabolicField[var16 + 2 + (var17 + 2) * 5] / (var19 + 2.0F);
                  if (var18.minHeight > var15.minHeight) {
                     var21 /= 2.0F;
                  }

                  var11 += var20 * var21;
                  var12 += var19 * var21;
                  var13 += var21;
               }
            }

            var11 /= var13;
            var12 /= var13;
            var11 = var11 * 0.9F + 0.1F;
            var12 = (var12 * 4.0F - 1.0F) / 8.0F;
            double var43 = this.C[var8] / (double)8000.0F;
            if (var43 < (double)0.0F) {
               var43 = -var43 * 0.3;
            }

            var43 = var43 * (double)3.0F - (double)2.0F;
            if (var43 < (double)0.0F) {
               var43 /= (double)2.0F;
               if (var43 < (double)-1.0F) {
                  var43 = (double)-1.0F;
               }

               var43 /= 1.4;
               var43 /= (double)2.0F;
            } else {
               if (var43 > (double)1.0F) {
                  var43 = (double)1.0F;
               }

               var43 /= (double)8.0F;
            }

            ++var8;
            double var48 = (double)var12;
            double var51 = (double)var11;
            var48 += var43 * 0.2;
            var48 = var48 * (double)this.settings.baseSize / (double)8.0F;
            double var22 = (double)this.settings.baseSize + var48 * (double)4.0F;

            for(int var24 = 0; var24 < 33; ++var24) {
               double var25 = ((double)var24 - var22) * (double)this.settings.stretchY * (double)128.0F / (double)256.0F / var51;
               if (var25 < (double)0.0F) {
                  var25 *= (double)4.0F;
               }

               double var27 = this.y[var7] / (double)this.settings.lowerLimitScale;
               double var29 = this.q[var7] / (double)this.settings.upperLimitScale;
               double var31 = (this.v[var7] / (double)10.0F + (double)1.0F) / (double)2.0F;
               double var33 = MathHelper.denormalizeClamp(var27, var29, var31) - var25;
               if (var24 > 29) {
                  double var35 = (double)((float)(var24 - 29) / 3.0F);
                  var33 = var33 * ((double)1.0F - var35) + (double)-10.0F * var35;
               }

               this.w[var7] = var33;
               ++var7;
            }
         }
      }

   }

   public boolean chunkExists(int var1, int var2) {
      return true;
   }

   public void populate(IChunkProvider var1, int var2, int var3) {
      BlockFalling.fallInstantly = true;
      int var5 = var2 * 16;
      int var6 = var3 * 16;
      BlockPos var7 = new BlockPos(var5, 0, var6);
      BiomeGenBase var8 = this.worldObj.getBiomeGenForCoords(var7.add(16, 0, 16));
      this.rand.setSeed(this.worldObj.getTotalWorldTime());
      long var9 = this.rand.nextLong() / 2L * 2L + 1L;
      long var11 = this.rand.nextLong() / 2L * 2L + 1L;
      this.rand.setSeed((long)var2 * var9 + (long)var3 * var11 ^ this.worldObj.getTotalWorldTime());
      boolean var13 = false;
      ChunkCoordIntPair var14 = new ChunkCoordIntPair(var2, var3);
      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generateStructure(this.worldObj, this.rand, var14);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         var13 = this.villageGenerator.generateStructure(this.worldObj, this.rand, var14);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generateStructure(this.worldObj, this.rand, var14);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generateStructure(this.worldObj, this.rand, var14);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, var14);
      }

      if (var8 != BiomeGenBase.desert && var8 != BiomeGenBase.desertHills && this.settings.useWaterLakes && !var13 && this.rand.nextInt(this.settings.waterLakeChance) == 0) {
         int var15 = this.rand.nextInt(16) + 8;
         int var16 = this.rand.nextInt(256);
         int var17 = this.rand.nextInt(16) + 8;
         (new WorldGenLakes(Blocks.water)).generate(this.worldObj, this.rand, var7.add(var15, var16, var17));
      }

      if (!var13 && this.rand.nextInt(this.settings.lavaLakeChance / 10) == 0 && this.settings.useLavaLakes) {
         int var20 = this.rand.nextInt(16) + 8;
         int var23 = this.rand.nextInt(this.rand.nextInt(248) + 8);
         int var26 = this.rand.nextInt(16) + 8;
         if (var23 < this.worldObj.a() || this.rand.nextInt(this.settings.lavaLakeChance / 8) == 0) {
            (new WorldGenLakes(Blocks.lava)).generate(this.worldObj, this.rand, var7.add(var20, var23, var26));
         }
      }

      if (this.settings.useDungeons) {
         for(int var21 = 0; var21 < this.settings.dungeonChance; ++var21) {
            int var24 = this.rand.nextInt(16) + 8;
            int var27 = this.rand.nextInt(256);
            int var18 = this.rand.nextInt(16) + 8;
            (new WorldGenDungeons()).generate(this.worldObj, this.rand, var7.add(var24, var27, var18));
         }
      }

      var8.decorate(this.worldObj, this.rand, new BlockPos(var5, 0, var6));
      SpawnerAnimals.performWorldGenSpawning(this.worldObj, var8, var5 + 8, var6 + 8, 16, 16, this.rand);
      var7 = var7.add(8, 0, 8);

      for(int var22 = 0; var22 < 16; ++var22) {
         for(int var25 = 0; var25 < 16; ++var25) {
            BlockPos var28 = this.worldObj.getPrecipitationHeight(var7.add(var22, 0, var25));
            BlockPos var29 = var28.down();
            if (this.worldObj.s(var29)) {
               this.worldObj.setBlockState(var29, Blocks.ice.getDefaultState(), 2);
            }

            if (this.worldObj.canSnowAtBody(var28, true)) {
               this.worldObj.setBlockState(var28, Blocks.snow_layer.getDefaultState(), 2);
            }
         }
      }

      BlockFalling.fallInstantly = false;
   }

   public boolean populateChunk(IChunkProvider var1, Chunk var2, int var3, int var4) {
      boolean var5 = false;
      if (this.settings.useMonuments && this.mapFeaturesEnabled && var2.getInhabitedTime() < 3600L) {
         var5 |= this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, new ChunkCoordIntPair(var3, var4));
      }

      return var5;
   }

   public boolean saveChunks(boolean var1, IProgressUpdate var2) {
      return true;
   }

   public void saveExtraData() {
   }

   public boolean unloadQueuedChunks() {
      return false;
   }

   public boolean canSave() {
      return true;
   }

   public String makeString() {
      return "RandomLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      BiomeGenBase var3 = this.worldObj.getBiomeGenForCoords(var2);
      if (this.mapFeaturesEnabled) {
         if (var1 == EnumCreatureType.MONSTER && this.scatteredFeatureGenerator.o(var2)) {
            return this.scatteredFeatureGenerator.getScatteredFeatureSpawnList();
         }

         if (var1 == EnumCreatureType.MONSTER && this.settings.useMonuments && this.oceanMonumentGenerator.isPositionInStructure(this.worldObj, var2)) {
            return this.oceanMonumentGenerator.getScatteredFeatureSpawnList();
         }
      }

      return var3.getSpawnableList(var1);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      return "Stronghold".equals(var2) && this.strongholdGenerator != null ? this.strongholdGenerator.getClosestStrongholdPos(var1, var3) : null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         this.villageGenerator.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }
}
