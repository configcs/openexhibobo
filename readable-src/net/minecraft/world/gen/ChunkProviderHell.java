package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenFire;
import net.minecraft.world.gen.feature.WorldGenGlowStone1;
import net.minecraft.world.gen.feature.WorldGenGlowStone2;
import net.minecraft.world.gen.feature.WorldGenHellLava;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.MapGenNetherBridge;

public class ChunkProviderHell implements IChunkProvider {
   public final World worldObj;
   public final boolean j;
   public final Random hellRNG;
   public double[] Z = new double[256];
   public double[] r = new double[256];
   public double[] F = new double[256];
   public double[] Q;
   public final NoiseGeneratorOctaves netherNoiseGen1;
   public final NoiseGeneratorOctaves netherNoiseGen2;
   public final NoiseGeneratorOctaves netherNoiseGen3;
   public final NoiseGeneratorOctaves P;
   public final NoiseGeneratorOctaves t;
   public final NoiseGeneratorOctaves netherNoiseGen6;
   public final NoiseGeneratorOctaves netherNoiseGen7;
   public final WorldGenFire g = new WorldGenFire();
   public final WorldGenGlowStone1 e = new WorldGenGlowStone1();
   public final WorldGenGlowStone2 i = new WorldGenGlowStone2();
   public final WorldGenerator W;
   public final WorldGenHellLava D;
   public final WorldGenHellLava y;
   public final GeneratorBushFeature U;
   public final GeneratorBushFeature s;
   public final MapGenNetherBridge genNetherBridge;
   public final MapGenBase netherCaveGenerator;
   double[] noiseData1;
   double[] noiseData2;
   double[] noiseData3;
   double[] noiseData4;
   double[] noiseData5;
   public static final String a = "HellRandomLevelSource";

   public ChunkProviderHell(World var1, boolean var2, long var3) {
      this.W = new WorldGenMinable(Blocks.quartz_ore.getDefaultState(), 14, BlockHelper.forBlock(Blocks.netherrack));
      this.D = new WorldGenHellLava(Blocks.flowing_lava, true);
      this.y = new WorldGenHellLava(Blocks.flowing_lava, false);
      this.U = new GeneratorBushFeature(Blocks.brown_mushroom);
      this.s = new GeneratorBushFeature(Blocks.red_mushroom);
      this.genNetherBridge = new MapGenNetherBridge();
      this.netherCaveGenerator = new MapGenCavesHell();
      this.worldObj = var1;
      this.j = var2;
      this.hellRNG = new Random(var3);
      this.netherNoiseGen1 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen2 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen3 = new NoiseGeneratorOctaves(this.hellRNG, 8);
      this.P = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.t = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.netherNoiseGen6 = new NoiseGeneratorOctaves(this.hellRNG, 10);
      this.netherNoiseGen7 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      var1.v(63);
   }

   public void n(int var1, int var2, ChunkPrimer var3) {
      byte var5 = 4;
      int var6 = this.worldObj.a() / 2 + 1;
      int var7 = var5 + 1;
      byte var8 = 17;
      int var9 = var5 + 1;
      this.Q = this.initializeNoiseField(this.Q, var1 * var5, 0, var2 * var5, var7, var8, var9);

      for(int var10 = 0; var10 < var5; ++var10) {
         for(int var11 = 0; var11 < var5; ++var11) {
            for(int var12 = 0; var12 < 16; ++var12) {
               double var13 = (double)0.125F;
               double var15 = this.Q[((var10 + 0) * var9 + var11 + 0) * var8 + var12 + 0];
               double var17 = this.Q[((var10 + 0) * var9 + var11 + 1) * var8 + var12 + 0];
               double var19 = this.Q[((var10 + 1) * var9 + var11 + 0) * var8 + var12 + 0];
               double var21 = this.Q[((var10 + 1) * var9 + var11 + 1) * var8 + var12 + 0];
               double var23 = (this.Q[((var10 + 0) * var9 + var11 + 0) * var8 + var12 + 1] - var15) * var13;
               double var25 = (this.Q[((var10 + 0) * var9 + var11 + 1) * var8 + var12 + 1] - var17) * var13;
               double var27 = (this.Q[((var10 + 1) * var9 + var11 + 0) * var8 + var12 + 1] - var19) * var13;
               double var29 = (this.Q[((var10 + 1) * var9 + var11 + 1) * var8 + var12 + 1] - var21) * var13;

               for(int var31 = 0; var31 < 8; ++var31) {
                  double var32 = (double)0.25F;
                  double var34 = var15;
                  double var36 = var17;
                  double var38 = (var19 - var15) * var32;
                  double var40 = (var21 - var17) * var32;

                  for(int var42 = 0; var42 < 4; ++var42) {
                     double var43 = (double)0.25F;
                     double var45 = var34;
                     double var47 = (var36 - var34) * var43;

                     for(int var49 = 0; var49 < 4; ++var49) {
                        IBlockState var50 = null;
                        if (var12 * 8 + var31 < var6) {
                           var50 = Blocks.lava.getDefaultState();
                        }

                        if (var45 > (double)0.0F) {
                           var50 = Blocks.netherrack.getDefaultState();
                        }

                        int var51 = var42 + var10 * 4;
                        int var52 = var31 + var12 * 8;
                        int var53 = var49 + var11 * 4;
                        var3.setBlockState(var51, var52, var53, var50);
                        var45 += var47;
                     }

                     var34 += var38;
                     var36 += var40;
                  }

                  var15 += var23;
                  var17 += var25;
                  var19 += var27;
                  var21 += var29;
               }
            }
         }
      }

   }

   public void y(int var1, int var2, ChunkPrimer var3) {
      int var5 = this.worldObj.a() + 1;
      double var6 = (double)0.03125F;
      this.Z = this.P.generateNoiseOctaves(this.Z, var1 * 16, var2 * 16, 0, 16, 16, 1, var6, var6, (double)1.0F);
      this.r = this.P.generateNoiseOctaves(this.r, var1 * 16, 109, var2 * 16, 16, 1, 16, var6, (double)1.0F, var6);
      this.F = this.t.generateNoiseOctaves(this.F, var1 * 16, var2 * 16, 0, 16, 16, 1, var6 * (double)2.0F, var6 * (double)2.0F, var6 * (double)2.0F);

      for(int var8 = 0; var8 < 16; ++var8) {
         for(int var9 = 0; var9 < 16; ++var9) {
            boolean var10 = this.Z[var8 + var9 * 16] + this.hellRNG.nextDouble() * 0.2 > (double)0.0F;
            boolean var11 = this.r[var8 + var9 * 16] + this.hellRNG.nextDouble() * 0.2 > (double)0.0F;
            int var12 = (int)(this.F[var8 + var9 * 16] / (double)3.0F + (double)3.0F + this.hellRNG.nextDouble() * (double)0.25F);
            int var13 = -1;
            IBlockState var14 = Blocks.netherrack.getDefaultState();
            IBlockState var15 = Blocks.netherrack.getDefaultState();

            for(int var16 = 127; var16 >= 0; --var16) {
               if (var16 < 127 - this.hellRNG.nextInt(5) && var16 > this.hellRNG.nextInt(5)) {
                  IBlockState var17 = var3.getBlockState(var9, var16, var8);
                  if (var17.getBlock() != null && var17.getBlock().getMaterial() != Material.air) {
                     if (var17.getBlock() == Blocks.netherrack) {
                        if (var13 == -1) {
                           if (var12 <= 0) {
                              var14 = null;
                              var15 = Blocks.netherrack.getDefaultState();
                           } else if (var16 >= var5 - 4 && var16 <= var5 + 1) {
                              var14 = Blocks.netherrack.getDefaultState();
                              var15 = Blocks.netherrack.getDefaultState();
                              if (var11) {
                                 var14 = Blocks.gravel.getDefaultState();
                                 var15 = Blocks.netherrack.getDefaultState();
                              }

                              if (var10) {
                                 var14 = Blocks.soul_sand.getDefaultState();
                                 var15 = Blocks.soul_sand.getDefaultState();
                              }
                           }

                           if (var16 < var5 && (var14 == null || var14.getBlock().getMaterial() == Material.air)) {
                              var14 = Blocks.lava.getDefaultState();
                           }

                           var13 = var12;
                           if (var16 >= var5 - 1) {
                              var3.setBlockState(var9, var16, var8, var14);
                           } else {
                              var3.setBlockState(var9, var16, var8, var15);
                           }
                        } else if (var13 > 0) {
                           --var13;
                           var3.setBlockState(var9, var16, var8, var15);
                        }
                     }
                  } else {
                     var13 = -1;
                  }
               } else {
                  var3.setBlockState(var9, var16, var8, Blocks.bedrock.getDefaultState());
               }
            }
         }
      }

   }

   public Chunk provideChunk(int var1, int var2) {
      this.hellRNG.setSeed((long)var1 * 341873128712L + (long)var2 * 132897987541L);
      ChunkPrimer var4 = new ChunkPrimer();
      this.n(var1, var2, var4);
      this.y(var1, var2, var4);
      this.netherCaveGenerator.generate(this, this.worldObj, var1, var2, var4);
      if (this.j) {
         this.genNetherBridge.generate(this, this.worldObj, var1, var2, var4);
      }

      Chunk var5 = new Chunk(this.worldObj, var4, var1, var2);
      BiomeGenBase[] var6 = this.worldObj.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, var1 * 16, var2 * 16, 16, 16);
      byte[] var7 = var5.getBiomeArray();

      for(int var8 = 0; var8 < var7.length; ++var8) {
         var7[var8] = (byte)var6[var8].biomeID;
      }

      var5.resetRelightChecks();
      return var5;
   }

   public double[] initializeNoiseField(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var1 == null) {
         var1 = new double[var5 * var6 * var7];
      }

      double var9 = 684.412;
      double var11 = 2053.236;
      this.noiseData4 = this.netherNoiseGen6.generateNoiseOctaves(this.noiseData4, var2, var3, var4, var5, 1, var7, (double)1.0F, (double)0.0F, (double)1.0F);
      this.noiseData5 = this.netherNoiseGen7.generateNoiseOctaves(this.noiseData5, var2, var3, var4, var5, 1, var7, (double)100.0F, (double)0.0F, (double)100.0F);
      this.noiseData1 = this.netherNoiseGen3.generateNoiseOctaves(this.noiseData1, var2, var3, var4, var5, var6, var7, var9 / (double)80.0F, var11 / (double)60.0F, var9 / (double)80.0F);
      this.noiseData2 = this.netherNoiseGen1.generateNoiseOctaves(this.noiseData2, var2, var3, var4, var5, var6, var7, var9, var11, var9);
      this.noiseData3 = this.netherNoiseGen2.generateNoiseOctaves(this.noiseData3, var2, var3, var4, var5, var6, var7, var9, var11, var9);
      int var13 = 0;
      double[] var14 = new double[var6];

      for(int var15 = 0; var15 < var6; ++var15) {
         var14[var15] = Math.cos((double)var15 * Math.PI * (double)6.0F / (double)var6) * (double)2.0F;
         double var16 = (double)var15;
         if (var15 > var6 / 2) {
            var16 = (double)(var6 - 1 - var15);
         }

         if (var16 < (double)4.0F) {
            var16 = (double)4.0F - var16;
            var14[var15] -= var16 * var16 * var16 * (double)10.0F;
         }
      }

      for(int var32 = 0; var32 < var5; ++var32) {
         for(int var34 = 0; var34 < var7; ++var34) {
            double var17 = (double)0.0F;

            for(int var19 = 0; var19 < var6; ++var19) {
               double var20 = (double)0.0F;
               double var22 = var14[var19];
               double var24 = this.noiseData2[var13] / (double)512.0F;
               double var26 = this.noiseData3[var13] / (double)512.0F;
               double var28 = (this.noiseData1[var13] / (double)10.0F + (double)1.0F) / (double)2.0F;
               if (var28 < (double)0.0F) {
                  var20 = var24;
               } else if (var28 > (double)1.0F) {
                  var20 = var26;
               } else {
                  var20 = var24 + (var26 - var24) * var28;
               }

               var20 -= var22;
               if (var19 > var6 - 4) {
                  double var30 = (double)((float)(var19 - (var6 - 4)) / 3.0F);
                  var20 = var20 * ((double)1.0F - var30) + (double)-10.0F * var30;
               }

               if ((double)var19 < var17) {
                  double var37 = (var17 - (double)var19) / (double)4.0F;
                  var37 = MathHelper.clampDouble(var37, (double)0.0F, (double)1.0F);
                  var20 = var20 * ((double)1.0F - var37) + (double)-10.0F * var37;
               }

               var1[var13] = var20;
               ++var13;
            }
         }
      }

      return var1;
   }

   public boolean chunkExists(int var1, int var2) {
      return true;
   }

   public void populate(IChunkProvider var1, int var2, int var3) {
      BlockFalling.fallInstantly = true;
      BlockPos var5 = new BlockPos(var2 * 16, 0, var3 * 16);
      ChunkCoordIntPair var6 = new ChunkCoordIntPair(var2, var3);
      this.genNetherBridge.generateStructure(this.worldObj, this.hellRNG, var6);

      for(int var7 = 0; var7 < 8; ++var7) {
         this.y.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for(int var8 = 0; var8 < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1) + 1; ++var8) {
         this.g.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for(int var9 = 0; var9 < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1); ++var9) {
         this.e.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for(int var10 = 0; var10 < 10; ++var10) {
         this.i.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      if (this.hellRNG.nextBoolean()) {
         this.U.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      if (this.hellRNG.nextBoolean()) {
         this.s.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      for(int var11 = 0; var11 < 16; ++var11) {
         this.W.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
      }

      for(int var12 = 0; var12 < 16; ++var12) {
         this.D.generate(this.worldObj, this.hellRNG, var5.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
      }

      BlockFalling.fallInstantly = false;
   }

   public boolean populateChunk(IChunkProvider var1, Chunk var2, int var3, int var4) {
      return false;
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
      return "HellRandomLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      if (var1 == EnumCreatureType.MONSTER) {
         if (this.genNetherBridge.u(var2)) {
            return this.genNetherBridge.getSpawnList();
         }

         if (this.genNetherBridge.isPositionInStructure(this.worldObj, var2) && this.worldObj.getBlockState(var2.down()).getBlock() == Blocks.nether_brick) {
            return this.genNetherBridge.getSpawnList();
         }
      }

      BiomeGenBase var3 = this.worldObj.getBiomeGenForCoords(var2);
      return var3.getSpawnableList(var1);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
      this.genNetherBridge.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }
}
