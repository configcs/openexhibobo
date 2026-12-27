package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenSwamp extends BiomeGenBase {
   public BiomeGenSwamp(int var1) {
      super(var1);
      this.theBiomeDecorator.treesPerChunk = 2;
      this.theBiomeDecorator.flowersPerChunk = 1;
      this.theBiomeDecorator.deadBushPerChunk = 1;
      this.theBiomeDecorator.mushroomsPerChunk = 8;
      this.theBiomeDecorator.reedsPerChunk = 10;
      this.theBiomeDecorator.s = 1;
      this.theBiomeDecorator.L = 4;
      this.theBiomeDecorator.E = 0;
      this.theBiomeDecorator.w = 0;
      this.theBiomeDecorator.grassPerChunk = 5;
      this.g = 14745518;
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntitySlime.class, 1, 1, 1));
   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return this.worldGeneratorSwamp;
   }

   public int getGrassColorAtPos(BlockPos var1) {
      double var2 = B.W((double)var1.getX() * 0.0225, (double)var1.getZ() * 0.0225);
      return var2 < -0.1 ? 5011004 : 6975545;
   }

   public int getFoliageColorAtPos(BlockPos var1) {
      return 6975545;
   }

   public BlockFlower$EnumFlowerType pickRandomFlower(Random var1, BlockPos var2) {
      return BlockFlower$EnumFlowerType.BLUE_ORCHID;
   }

   public void genTerrainBlocks(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      double var9 = B.W((double)var4 * (double)0.25F, (double)var5 * (double)0.25F);
      if (var9 > (double)0.0F) {
         int var11 = var4 & 15;
         int var12 = var5 & 15;

         for(int var13 = 255; var13 >= 0; --var13) {
            if (var3.getBlockState(var12, var13, var11).getBlock().getMaterial() != Material.air) {
               if (var13 == 62 && var3.getBlockState(var12, var13, var11).getBlock() != Blocks.water) {
                  var3.setBlockState(var12, var13, var11, Blocks.water.getDefaultState());
                  if (var9 < 0.12) {
                     var3.setBlockState(var12, var13 + 1, var11, Blocks.waterlily.getDefaultState());
                  }
               }
               break;
            }
         }
      }

      this.generateBiomeTerrain(var1, var2, var3, var4, var5, var6);
   }
}
