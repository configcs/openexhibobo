package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDirt$DirtType;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSand$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMesa extends BiomeGenBase {
   public IBlockState[] tN;
   public long tl;
   public NoiseGeneratorPerlin t_;
   public NoiseGeneratorPerlin tg;
   public NoiseGeneratorPerlin tS;
   public boolean tX;
   public boolean tk;

   public BiomeGenMesa(int var1, boolean var2, boolean var3) {
      super(var1);
      this.tX = var2;
      this.tk = var3;
      this.setDisableRain();
      this.setTemperatureRainfall(2.0F, 0.0F);
      this.spawnableCreatureList.clear();
      this.topBlock = Blocks.sand.getDefaultState().withProperty(BlockSand.VARIANT, BlockSand$EnumType.RED_SAND);
      this.fillerBlock = Blocks.stained_hardened_clay.getDefaultState();
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.deadBushPerChunk = 20;
      this.theBiomeDecorator.reedsPerChunk = 3;
      this.theBiomeDecorator.cactiPerChunk = 5;
      this.theBiomeDecorator.flowersPerChunk = 0;
      this.spawnableCreatureList.clear();
      if (var3) {
         this.theBiomeDecorator.treesPerChunk = 5;
      }

   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return this.worldGeneratorTrees;
   }

   public int getFoliageColorAtPos(BlockPos var1) {
      return 10387789;
   }

   public int getGrassColorAtPos(BlockPos var1) {
      return 9470285;
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      super.decorate(var1, var2, var3);
   }

   public void genTerrainBlocks(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      if (this.tN == null || this.tl != var1.getTotalWorldTime()) {
         this.f(var1.getTotalWorldTime());
      }

      if (this.t_ == null || this.tg == null || this.tl != var1.getTotalWorldTime()) {
         Random var9 = new Random(this.tl);
         this.t_ = new NoiseGeneratorPerlin(var9, 4);
         this.tg = new NoiseGeneratorPerlin(var9, 1);
      }

      this.tl = var1.getTotalWorldTime();
      double var23 = (double)0.0F;
      if (this.tX) {
         int var11 = (var4 & -16) + (var5 & 15);
         int var12 = (var5 & -16) + (var4 & 15);
         double var13 = Math.min(Math.abs(var6), this.t_.W((double)var11 * (double)0.25F, (double)var12 * (double)0.25F));
         if (var13 > (double)0.0F) {
            double var15 = (double)0.001953125F;
            double var17 = Math.abs(this.tg.W((double)var11 * var15, (double)var12 * var15));
            var23 = var13 * var13 * (double)2.5F;
            double var19 = Math.ceil(var17 * (double)50.0F) + (double)14.0F;
            if (var23 > var19) {
               var23 = var19;
            }

            var23 += (double)64.0F;
         }
      }

      int var25 = var4 & 15;
      int var26 = var5 & 15;
      int var27 = var1.a();
      IBlockState var14 = Blocks.stained_hardened_clay.getDefaultState();
      IBlockState var28 = this.fillerBlock;
      int var16 = (int)(var6 / (double)3.0F + (double)3.0F + var2.nextDouble() * (double)0.25F);
      boolean var29 = Math.cos(var6 / (double)3.0F * Math.PI) > (double)0.0F;
      int var18 = -1;
      boolean var30 = false;

      for(int var20 = 255; var20 >= 0; --var20) {
         if (var3.getBlockState(var26, var20, var25).getBlock().getMaterial() == Material.air && var20 < (int)var23) {
            var3.setBlockState(var26, var20, var25, Blocks.stone.getDefaultState());
         }

         if (var20 <= var2.nextInt(5)) {
            var3.setBlockState(var26, var20, var25, Blocks.bedrock.getDefaultState());
         } else {
            IBlockState var21 = var3.getBlockState(var26, var20, var25);
            if (var21.getBlock().getMaterial() == Material.air) {
               var18 = -1;
            } else if (var21.getBlock() == Blocks.stone) {
               if (var18 == -1) {
                  var30 = false;
                  if (var16 <= 0) {
                     var14 = null;
                     var28 = Blocks.stone.getDefaultState();
                  } else if (var20 >= var27 - 4 && var20 <= var27 + 1) {
                     var14 = Blocks.stained_hardened_clay.getDefaultState();
                     var28 = this.fillerBlock;
                  }

                  if (var20 < var27 && (var14 == null || var14.getBlock().getMaterial() == Material.air)) {
                     var14 = Blocks.water.getDefaultState();
                  }

                  var18 = var16 + Math.max(0, var20 - var27);
                  if (var20 < var27 - 1) {
                     var3.setBlockState(var26, var20, var25, var28);
                     if (var28.getBlock() == Blocks.stained_hardened_clay) {
                        var3.setBlockState(var26, var20, var25, var28.getBlock().getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE));
                     }
                  } else if (this.tk && var20 > 86 + var16 * 2) {
                     if (var29) {
                        var3.setBlockState(var26, var20, var25, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.COARSE_DIRT));
                     } else {
                        var3.setBlockState(var26, var20, var25, Blocks.grass.getDefaultState());
                     }
                  } else if (var20 <= var27 + 3 + var16) {
                     var3.setBlockState(var26, var20, var25, this.topBlock);
                     var30 = true;
                  } else {
                     IBlockState var22;
                     if (var20 >= 64 && var20 <= 127) {
                        if (var29) {
                           var22 = Blocks.hardened_clay.getDefaultState();
                        } else {
                           var22 = this.v(var4, var20, var5);
                        }
                     } else {
                        var22 = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
                     }

                     var3.setBlockState(var26, var20, var25, var22);
                  }
               } else if (var18 > 0) {
                  --var18;
                  if (var30) {
                     var3.setBlockState(var26, var20, var25, Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE));
                  } else {
                     IBlockState var31 = this.v(var4, var20, var5);
                     var3.setBlockState(var26, var20, var25, var31);
                  }
               }
            }
         }
      }

   }

   public void f(long var1) {
      this.tN = new IBlockState[64];
      Arrays.fill(this.tN, Blocks.hardened_clay.getDefaultState());
      Random var4 = new Random(var1);
      this.tS = new NoiseGeneratorPerlin(var4, 1);

      for(int var13 = 0; var13 < 64; ++var13) {
         var13 += var4.nextInt(5) + 1;
         if (var13 < 64) {
            this.tN[var13] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
         }
      }

      int var14 = var4.nextInt(4) + 2;

      for(int var6 = 0; var6 < var14; ++var6) {
         int var7 = var4.nextInt(3) + 1;
         int var8 = var4.nextInt(64);

         for(int var9 = 0; var8 + var9 < 64 && var9 < var7; ++var9) {
            this.tN[var8 + var9] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.YELLOW);
         }
      }

      int var15 = var4.nextInt(4) + 2;

      for(int var16 = 0; var16 < var15; ++var16) {
         int var18 = var4.nextInt(3) + 2;
         int var21 = var4.nextInt(64);

         for(int var10 = 0; var21 + var10 < 64 && var10 < var18; ++var10) {
            this.tN[var21 + var10] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BROWN);
         }
      }

      int var17 = var4.nextInt(4) + 2;

      for(int var19 = 0; var19 < var17; ++var19) {
         int var22 = var4.nextInt(3) + 1;
         int var24 = var4.nextInt(64);

         for(int var11 = 0; var24 + var11 < 64 && var11 < var22; ++var11) {
            this.tN[var24 + var11] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED);
         }
      }

      int var20 = var4.nextInt(3) + 3;
      int var23 = 0;

      for(int var25 = 0; var25 < var20; ++var25) {
         byte var26 = 1;
         var23 += var4.nextInt(16) + 4;

         for(int var12 = 0; var23 + var12 < 64 && var12 < var26; ++var12) {
            this.tN[var23 + var12] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE);
            if (var23 + var12 > 1 && var4.nextBoolean()) {
               this.tN[var23 + var12 - 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
            }

            if (var23 + var12 < 63 && var4.nextBoolean()) {
               this.tN[var23 + var12 + 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
            }
         }
      }

   }

   public IBlockState v(int var1, int var2, int var3) {
      int var4 = (int)Math.round(this.tS.W((double)var1 * (double)1.0F / (double)512.0F, (double)var1 * (double)1.0F / (double)512.0F) * (double)2.0F);
      return this.tN[(var2 + var4 + 64) % 64];
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      boolean var3 = this.biomeID == BiomeGenBase.mesa.biomeID;
      BiomeGenMesa var4 = new BiomeGenMesa(var1, var3, this.tk);
      if (!var3) {
         var4.setHeight(h);
         var4.setBiomeName(this.biomeName + " M");
      } else {
         var4.setBiomeName(this.biomeName + " (Bryce)");
      }

      var4.E(this.color, true);
      return var4;
   }
}
