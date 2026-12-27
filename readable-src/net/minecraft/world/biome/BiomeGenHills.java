package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockSilverfish$EnumType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenHills extends BiomeGenBase {
   public WorldGenerator theWorldGenerator;
   public WorldGenTaiga2 Bp;
   public int BQ;
   public int Bb;
   public int B_;
   public int B2;
   public static final String bb = " M";

   public BiomeGenHills(int var1, boolean var2) {
      super(var1);
      this.theWorldGenerator = new WorldGenMinable(Blocks.monster_egg.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish$EnumType.STONE), 9);
      this.Bp = new WorldGenTaiga2(false);
      this.BQ = 0;
      this.Bb = 1;
      this.B_ = 2;
      this.B2 = this.BQ;
      if (var2) {
         this.theBiomeDecorator.treesPerChunk = 3;
         this.B2 = this.Bb;
      }

   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return (WorldGenAbstractTree)(var1.nextInt(3) > 0 ? this.Bp : super.genBigTreeChance(var1));
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      super.decorate(var1, var2, var3);
      int var5 = 3 + var2.nextInt(6);

      for(int var6 = 0; var6 < var5; ++var6) {
         int var7 = var2.nextInt(16);
         int var8 = var2.nextInt(28) + 4;
         int var9 = var2.nextInt(16);
         BlockPos var10 = var3.add(var7, var8, var9);
         if (var1.getBlockState(var10).getBlock() == Blocks.stone) {
            var1.setBlockState(var10, Blocks.emerald_ore.getDefaultState(), 2);
         }
      }

      for(int var11 = 0; var11 < 7; ++var11) {
         int var12 = var2.nextInt(16);
         int var13 = var2.nextInt(64);
         int var14 = var2.nextInt(16);
         this.theWorldGenerator.generate(var1, var2, var3.add(var12, var13, var14));
      }

   }

   public void genTerrainBlocks(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      this.topBlock = Blocks.grass.getDefaultState();
      this.fillerBlock = Blocks.dirt.getDefaultState();
      if ((var6 < (double)-1.0F || var6 > (double)2.0F) && this.B2 == this.B_) {
         this.topBlock = Blocks.gravel.getDefaultState();
         this.fillerBlock = Blocks.gravel.getDefaultState();
      } else if (var6 > (double)1.0F && this.B2 != this.Bb) {
         this.topBlock = Blocks.stone.getDefaultState();
         this.fillerBlock = Blocks.stone.getDefaultState();
      }

      this.generateBiomeTerrain(var1, var2, var3, var4, var5, var6);
   }

   public BiomeGenHills mutateHills(BiomeGenBase var1) {
      this.B2 = this.B_;
      this.E(var1.color, true);
      this.setBiomeName(var1.biomeName + bb);
      this.setHeight(new BiomeGenBase$Height(var1.minHeight, var1.maxHeight));
      this.setTemperatureRainfall(var1.temperature, var1.rainfall);
      return this;
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      return (new BiomeGenHills(var1, false)).mutateHills(this);
   }
}
