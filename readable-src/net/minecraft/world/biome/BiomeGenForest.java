package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;

public class BiomeGenForest extends BiomeGenBase {
   public int CI;
   public static final WorldGenForest Cr = new WorldGenForest(false, true);
   public static final WorldGenForest C8 = new WorldGenForest(false, false);
   public static final WorldGenCanopyTree CB = new WorldGenCanopyTree(false);
   public static final String bb = "Flower Forest";

   public BiomeGenForest(int var1, int var2) {
      super(var1);
      this.CI = var2;
      this.theBiomeDecorator.treesPerChunk = 10;
      this.theBiomeDecorator.grassPerChunk = 2;
      if (this.CI == 1) {
         this.theBiomeDecorator.treesPerChunk = 6;
         this.theBiomeDecorator.flowersPerChunk = 100;
         this.theBiomeDecorator.grassPerChunk = 1;
      }

      this.t(5159473);
      this.setTemperatureRainfall(0.7F, 0.8F);
      if (this.CI == 2) {
         this.c = 353825;
         this.color = 3175492;
         this.setTemperatureRainfall(0.6F, 0.6F);
      }

      if (this.CI == 0) {
         this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityWolf.class, 5, 4, 4));
      }

      if (this.CI == 3) {
         this.theBiomeDecorator.treesPerChunk = -999;
      }

   }

   public BiomeGenBase E(int var1, boolean var2) {
      if (this.CI == 2) {
         this.c = 353825;
         this.color = var1;
         if (var2) {
            this.c = (this.c & 16711422) >> 1;
         }

         return this;
      } else {
         return super.E(var1, var2);
      }
   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return (WorldGenAbstractTree)(this.CI == 3 && var1.nextInt(3) > 0 ? CB : (this.CI != 2 && var1.nextInt(5) != 0 ? this.worldGeneratorTrees : C8));
   }

   public BlockFlower$EnumFlowerType pickRandomFlower(Random var1, BlockPos var2) {
      if (this.CI == 1) {
         double var3 = MathHelper.clampDouble(((double)1.0F + B.W((double)var2.getX() / (double)48.0F, (double)var2.getZ() / (double)48.0F)) / (double)2.0F, (double)0.0F, 0.9999);
         BlockFlower$EnumFlowerType var5 = BlockFlower$EnumFlowerType.values()[(int)(var3 * (double)BlockFlower$EnumFlowerType.values().length)];
         return var5 == BlockFlower$EnumFlowerType.BLUE_ORCHID ? BlockFlower$EnumFlowerType.POPPY : var5;
      } else {
         return super.pickRandomFlower(var1, var2);
      }
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      if (this.CI == 3) {
         for(int var5 = 0; var5 < 4; ++var5) {
            for(int var6 = 0; var6 < 4; ++var6) {
               int var7 = var5 * 4 + 1 + 8 + var2.nextInt(3);
               int var8 = var6 * 4 + 1 + 8 + var2.nextInt(3);
               BlockPos var9 = var1.getHeight(var3.add(var7, 0, var8));
               if (var2.nextInt(20) == 0) {
                  WorldGenBigMushroom var10 = new WorldGenBigMushroom();
                  var10.generate(var1, var2, var9);
               } else {
                  WorldGenAbstractTree var17 = this.genBigTreeChance(var2);
                  var17.I();
                  if (var17.generate(var1, var2, var9)) {
                     var17.C(var1, var2, var9);
                  }
               }
            }
         }
      }

      int var12 = var2.nextInt(5) - 3;
      if (this.CI == 1) {
         var12 += 2;
      }

      for(int var13 = 0; var13 < var12; ++var13) {
         int var14 = var2.nextInt(3);
         if (var14 == 0) {
            DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.SYRINGA);
         } else if (var14 == 1) {
            DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.ROSE);
         } else if (var14 == 2) {
            DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant$EnumPlantType.PAEONIA);
         }

         for(int var15 = 0; var15 < 5; ++var15) {
            int var16 = var2.nextInt(16) + 8;
            int var18 = var2.nextInt(16) + 8;
            int var11 = var2.nextInt(var1.getHeight(var3.add(var16, 0, var18)).getY() + 32);
            if (DOUBLE_PLANT_GENERATOR.generate(var1, var2, new BlockPos(var3.getX() + var16, var11, var3.getZ() + var18))) {
               break;
            }
         }
      }

      super.decorate(var1, var2, var3);
   }

   public int getGrassColorAtPos(BlockPos var1) {
      int var2 = super.getGrassColorAtPos(var1);
      return this.CI == 3 ? (var2 & 16711422) + 2634762 >> 1 : var2;
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      if (this.biomeID == BiomeGenBase.o.biomeID) {
         BiomeGenForest var2 = new BiomeGenForest(var1, 1);
         var2.setHeight(new BiomeGenBase$Height(this.minHeight, this.maxHeight + 0.2F));
         var2.setBiomeName(bb);
         var2.E(6976549, true);
         var2.t(8233509);
         return var2;
      } else {
         return (BiomeGenBase)(this.biomeID != BiomeGenBase.N.biomeID && this.biomeID != BiomeGenBase.F0.biomeID ? new BiomeGenForest$1(this, var1, this) : new BiomeGenForest$2(this, var1, this));
      }
   }
}
