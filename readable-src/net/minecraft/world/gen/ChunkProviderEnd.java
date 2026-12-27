package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderEnd implements IChunkProvider {
   public Random endRNG;
   public NoiseGeneratorOctaves D;
   public NoiseGeneratorOctaves N;
   public NoiseGeneratorOctaves t;
   public NoiseGeneratorOctaves W;
   public NoiseGeneratorOctaves e;
   public World endWorld;
   public double[] F;
   public BiomeGenBase[] biomesForGeneration;
   double[] noiseData1;
   double[] noiseData2;
   double[] noiseData3;
   double[] noiseData4;
   double[] noiseData5;
   public static final String a = "RandomLevelSource";

   public ChunkProviderEnd(World var1, long var2) {
      this.endWorld = var1;
      this.endRNG = new Random(var2);
      this.D = new NoiseGeneratorOctaves(this.endRNG, 16);
      this.N = new NoiseGeneratorOctaves(this.endRNG, 16);
      this.t = new NoiseGeneratorOctaves(this.endRNG, 8);
      this.W = new NoiseGeneratorOctaves(this.endRNG, 10);
      this.e = new NoiseGeneratorOctaves(this.endRNG, 16);
   }

   public void n(int var1, int var2, ChunkPrimer var3) {
      byte var5 = 2;
      int var6 = var5 + 1;
      byte var7 = 33;
      int var8 = var5 + 1;
      this.F = this.initializeNoiseField(this.F, var1 * var5, 0, var2 * var5, var6, var7, var8);

      for(int var9 = 0; var9 < var5; ++var9) {
         for(int var10 = 0; var10 < var5; ++var10) {
            for(int var11 = 0; var11 < 32; ++var11) {
               double var12 = (double)0.25F;
               double var14 = this.F[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
               double var16 = this.F[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
               double var18 = this.F[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
               double var20 = this.F[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
               double var22 = (this.F[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
               double var24 = (this.F[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
               double var26 = (this.F[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
               double var28 = (this.F[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

               for(int var30 = 0; var30 < 4; ++var30) {
                  double var31 = (double)0.125F;
                  double var33 = var14;
                  double var35 = var16;
                  double var37 = (var18 - var14) * var31;
                  double var39 = (var20 - var16) * var31;

                  for(int var41 = 0; var41 < 8; ++var41) {
                     double var42 = (double)0.125F;
                     double var44 = var33;
                     double var46 = (var35 - var33) * var42;

                     for(int var48 = 0; var48 < 8; ++var48) {
                        IBlockState var49 = null;
                        if (var44 > (double)0.0F) {
                           var49 = Blocks.end_stone.getDefaultState();
                        }

                        int var50 = var41 + var9 * 8;
                        int var51 = var30 + var11 * 4;
                        int var52 = var48 + var10 * 8;
                        var3.setBlockState(var50, var51, var52, var49);
                        var44 += var46;
                     }

                     var33 += var37;
                     var35 += var39;
                  }

                  var14 += var22;
                  var16 += var24;
                  var18 += var26;
                  var20 += var28;
               }
            }
         }
      }

   }

   public void L(ChunkPrimer var1) {
      for(int var3 = 0; var3 < 16; ++var3) {
         for(int var4 = 0; var4 < 16; ++var4) {
            byte var5 = 1;
            int var6 = -1;
            IBlockState var7 = Blocks.end_stone.getDefaultState();
            IBlockState var8 = Blocks.end_stone.getDefaultState();

            for(int var9 = 127; var9 >= 0; --var9) {
               IBlockState var10 = var1.getBlockState(var3, var9, var4);
               if (var10.getBlock().getMaterial() == Material.air) {
                  var6 = -1;
               } else if (var10.getBlock() == Blocks.stone) {
                  if (var6 == -1) {
                     if (var5 <= 0) {
                        var7 = Blocks.air.getDefaultState();
                        var8 = Blocks.end_stone.getDefaultState();
                     }

                     var6 = var5;
                     if (var9 >= 0) {
                        var1.setBlockState(var3, var9, var4, var7);
                     } else {
                        var1.setBlockState(var3, var9, var4, var8);
                     }
                  } else if (var6 > 0) {
                     --var6;
                     var1.setBlockState(var3, var9, var4, var8);
                  }
               }
            }
         }
      }

   }

   public Chunk provideChunk(int var1, int var2) {
      this.endRNG.setSeed((long)var1 * 341873128712L + (long)var2 * 132897987541L);
      ChunkPrimer var4 = new ChunkPrimer();
      this.biomesForGeneration = this.endWorld.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, var1 * 16, var2 * 16, 16, 16);
      this.n(var1, var2, var4);
      this.L(var4);
      Chunk var5 = new Chunk(this.endWorld, var4, var1, var2);
      byte[] var6 = var5.getBiomeArray();

      for(int var7 = 0; var7 < var6.length; ++var7) {
         var6[var7] = (byte)this.biomesForGeneration[var7].biomeID;
      }

      var5.generateSkylightMap();
      return var5;
   }

   public double[] initializeNoiseField(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var1 == null) {
         var1 = new double[var5 * var6 * var7];
      }

      double var9 = 684.412;
      double var11 = 684.412;
      this.noiseData4 = this.W.generateNoiseOctaves(this.noiseData4, var2, var4, var5, var7, 1.121, 1.121, (double)0.5F);
      this.noiseData5 = this.e.generateNoiseOctaves(this.noiseData5, var2, var4, var5, var7, (double)200.0F, (double)200.0F, (double)0.5F);
      var9 *= (double)2.0F;
      this.noiseData1 = this.t.generateNoiseOctaves(this.noiseData1, var2, var3, var4, var5, var6, var7, var9 / (double)80.0F, var11 / (double)160.0F, var9 / (double)80.0F);
      this.noiseData2 = this.D.generateNoiseOctaves(this.noiseData2, var2, var3, var4, var5, var6, var7, var9, var11, var9);
      this.noiseData3 = this.N.generateNoiseOctaves(this.noiseData3, var2, var3, var4, var5, var6, var7, var9, var11, var9);
      int var13 = 0;

      for(int var14 = 0; var14 < var5; ++var14) {
         for(int var15 = 0; var15 < var7; ++var15) {
            float var16 = (float)(var14 + var2) / 1.0F;
            float var17 = (float)(var15 + var4) / 1.0F;
            float var18 = 100.0F - MathHelper.sqrt_float(var16 * var16 + var17 * var17) * 8.0F;
            if (var18 > 80.0F) {
               var18 = 80.0F;
            }

            if (var18 < -100.0F) {
               var18 = -100.0F;
            }

            for(int var19 = 0; var19 < var6; ++var19) {
               double var20 = (double)0.0F;
               double var22 = this.noiseData2[var13] / (double)512.0F;
               double var24 = this.noiseData3[var13] / (double)512.0F;
               double var26 = (this.noiseData1[var13] / (double)10.0F + (double)1.0F) / (double)2.0F;
               if (var26 < (double)0.0F) {
                  var20 = var22;
               } else if (var26 > (double)1.0F) {
                  var20 = var24;
               } else {
                  var20 = var22 + (var24 - var22) * var26;
               }

               var20 -= (double)8.0F;
               var20 += (double)var18;
               byte var28 = 2;
               if (var19 > var6 / 2 - var28) {
                  double var29 = (double)((float)(var19 - (var6 / 2 - var28)) / 64.0F);
                  var29 = MathHelper.clampDouble(var29, (double)0.0F, (double)1.0F);
                  var20 = var20 * ((double)1.0F - var29) + (double)-3000.0F * var29;
               }

               var28 = 8;
               if (var19 < var28) {
                  double var37 = (double)((float)(var28 - var19) / ((float)var28 - 1.0F));
                  var20 = var20 * ((double)1.0F - var37) + (double)-30.0F * var37;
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
      BlockPos var4 = new BlockPos(var2 * 16, 0, var3 * 16);
      this.endWorld.getBiomeGenForCoords(var4.add(16, 0, 16)).decorate(this.endWorld, this.endWorld.rand, var4);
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
      return "RandomLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      return this.endWorld.getBiomeGenForCoords(var2).getSpawnableList(var1);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }
}
