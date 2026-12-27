package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDirt$DirtType;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;
import net.minecraft.block.BlockTallGrass$EnumType;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBlockBlob;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenTaiga extends BiomeGenBase {
   public static final WorldGenTaiga1 P2 = new WorldGenTaiga1();
   public static final WorldGenTaiga2 Ph = new WorldGenTaiga2(false);
   public static final WorldGenMegaPineTree P0 = new WorldGenMegaPineTree(false, false);
   public static final WorldGenMegaPineTree PT = new WorldGenMegaPineTree(false, true);
   public static final WorldGenBlockBlob PZ;
   public int PY;
   public static final String bb = "Mega Spruce Taiga";

   public BiomeGenTaiga(int var1, int var2) {
      super(var1);
      this.PY = var2;
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityWolf.class, 8, 4, 4));
      this.theBiomeDecorator.treesPerChunk = 10;
      if (var2 != 1 && var2 != 2) {
         this.theBiomeDecorator.grassPerChunk = 1;
         this.theBiomeDecorator.mushroomsPerChunk = 1;
      } else {
         this.theBiomeDecorator.grassPerChunk = 7;
         this.theBiomeDecorator.deadBushPerChunk = 1;
         this.theBiomeDecorator.mushroomsPerChunk = 3;
      }

   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return (WorldGenAbstractTree)((this.PY == 1 || this.PY == 2) && var1.nextInt(3) == 0 ? (this.PY != 2 && var1.nextInt(13) != 0 ? P0 : PT) : (var1.nextInt(3) == 0 ? P2 : Ph));
   }

   public WorldGenerator getRandomWorldGenForGrass(Random var1) {
      return var1.nextInt(5) > 0 ? new WorldGenTallGrass(BlockTallGrass$EnumType.FERN) : new WorldGenTallGrass(BlockTallGrass$EnumType.GRASS);
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      if (this.PY == 1 || this.PY == 2) {
         int var5 = var2.nextInt(3);

         for(int var6 = 0; var6 < var5; ++var6) {
            int var7 = var2.nextInt(16) + 8;
            int var8 = var2.nextInt(16) + 8;
            BlockPos var9 = var1.getHeight(var3.add(var7, 0, var8));
            PZ.generate(var1, var2, var9);
         }
      }

      DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.FERN);

      for(int var10 = 0; var10 < 7; ++var10) {
         int var11 = var2.nextInt(16) + 8;
         int var12 = var2.nextInt(16) + 8;
         int var13 = var2.nextInt(var1.getHeight(var3.add(var11, 0, var12)).getY() + 32);
         DOUBLE_PLANT_GENERATOR.generate(var1, var2, var3.add(var11, var13, var12));
      }

      super.decorate(var1, var2, var3);
   }

   public void genTerrainBlocks(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      if (this.PY == 1 || this.PY == 2) {
         this.topBlock = Blocks.grass.getDefaultState();
         this.fillerBlock = Blocks.dirt.getDefaultState();
         if (var6 > (double)1.75F) {
            this.topBlock = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.COARSE_DIRT);
         } else if (var6 > -0.95) {
            this.topBlock = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.PODZOL);
         }
      }

      this.generateBiomeTerrain(var1, var2, var3, var4, var5, var6);
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      return this.biomeID == BiomeGenBase.megaTaiga.biomeID ? (new BiomeGenTaiga(var1, 2)).E(5858897, true).setBiomeName(bb).t(5159473).setTemperatureRainfall(0.25F, 0.8F).setHeight(new BiomeGenBase$Height(this.minHeight, this.maxHeight)) : super.createMutatedBiome(var1);
   }

   static {
      PZ = new WorldGenBlockBlob(Blocks.mossy_cobblestone, 0);
   }
}
