package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BiomeGenPlains extends BiomeGenBase {
   public boolean wG;
   public static final String bb = "Sunflower Plains";

   public BiomeGenPlains(int var1) {
      super(var1);
      this.setTemperatureRainfall(0.8F, 0.4F);
      this.setHeight(J);
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityHorse.class, 5, 2, 6));
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.flowersPerChunk = 4;
      this.theBiomeDecorator.grassPerChunk = 10;
   }

   public BlockFlower$EnumFlowerType pickRandomFlower(Random var1, BlockPos var2) {
      double var3 = B.W((double)var2.getX() / (double)200.0F, (double)var2.getZ() / (double)200.0F);
      if (var3 < -0.8) {
         int var6 = var1.nextInt(4);
         switch (var6) {
            case 0:
               return BlockFlower$EnumFlowerType.ORANGE_TULIP;
            case 1:
               return BlockFlower$EnumFlowerType.RED_TULIP;
            case 2:
               return BlockFlower$EnumFlowerType.PINK_TULIP;
            case 3:
            default:
               return BlockFlower$EnumFlowerType.WHITE_TULIP;
         }
      } else if (var1.nextInt(3) > 0) {
         int var5 = var1.nextInt(3);
         return var5 == 0 ? BlockFlower$EnumFlowerType.POPPY : (var5 == 1 ? BlockFlower$EnumFlowerType.HOUSTONIA : BlockFlower$EnumFlowerType.OXEYE_DAISY);
      } else {
         return BlockFlower$EnumFlowerType.DANDELION;
      }
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      double var5 = B.W((double)(var3.getX() + 8) / (double)200.0F, (double)(var3.getZ() + 8) / (double)200.0F);
      if (var5 < -0.8) {
         this.theBiomeDecorator.flowersPerChunk = 15;
         this.theBiomeDecorator.grassPerChunk = 5;
      } else {
         this.theBiomeDecorator.flowersPerChunk = 4;
         this.theBiomeDecorator.grassPerChunk = 10;
         DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.GRASS);

         for(int var7 = 0; var7 < 7; ++var7) {
            int var8 = var2.nextInt(16) + 8;
            int var9 = var2.nextInt(16) + 8;
            int var10 = var2.nextInt(var1.getHeight(var3.add(var8, 0, var9)).getY() + 32);
            DOUBLE_PLANT_GENERATOR.generate(var1, var2, var3.add(var8, var10, var9));
         }
      }

      if (this.wG) {
         DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.SUNFLOWER);

         for(int var11 = 0; var11 < 10; ++var11) {
            int var12 = var2.nextInt(16) + 8;
            int var13 = var2.nextInt(16) + 8;
            int var14 = var2.nextInt(var1.getHeight(var3.add(var12, 0, var13)).getY() + 32);
            DOUBLE_PLANT_GENERATOR.generate(var1, var2, var3.add(var12, var14, var13));
         }
      }

      super.decorate(var1, var2, var3);
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      BiomeGenPlains var2 = new BiomeGenPlains(var1);
      var2.setBiomeName(bb);
      var2.wG = true;
      var2.setColor(9286496);
      var2.c = 14273354;
      return var2;
   }
}
