package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.block.BlockStone;
import net.minecraft.block.BlockStone$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.ChunkProviderSettings$Factory;
import net.minecraft.world.gen.GeneratorBushFeature;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCactus;
import net.minecraft.world.gen.feature.WorldGenClay;
import net.minecraft.world.gen.feature.WorldGenDeadBush;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenLiquids;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenPumpkin;
import net.minecraft.world.gen.feature.WorldGenReed;
import net.minecraft.world.gen.feature.WorldGenSand;
import net.minecraft.world.gen.feature.WorldGenWaterlily;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecorator {
   public World currentWorld;
   public Random randomGenerator;
   public BlockPos g;
   public ChunkProviderSettings chunkProviderSettings;
   public WorldGenerator b = new WorldGenClay(4);
   public WorldGenerator c;
   public WorldGenerator F;
   public WorldGenerator a;
   public WorldGenerator S;
   public WorldGenerator P;
   public WorldGenerator T;
   public WorldGenerator o;
   public WorldGenerator I;
   public WorldGenerator Z;
   public WorldGenerator i;
   public WorldGenerator D;
   public WorldGenerator O;
   public WorldGenerator r;
   public WorldGenFlowers yellowFlowerGen;
   public WorldGenerator l;
   public WorldGenerator R;
   public WorldGenerator j;
   public WorldGenerator B;
   public WorldGenerator C;
   public WorldGenerator W;
   public int L;
   public int treesPerChunk;
   public int flowersPerChunk;
   public int grassPerChunk;
   public int deadBushPerChunk;
   public int mushroomsPerChunk;
   public int reedsPerChunk;
   public int cactiPerChunk;
   public int w;
   public int E;
   public int s;
   public int u;
   public boolean generateLakes;
   public static final String e = "Already decorating";

   public BiomeDecorator() {
      this.c = new WorldGenSand(Blocks.sand, 7);
      this.F = new WorldGenSand(Blocks.gravel, 6);
      this.yellowFlowerGen = new WorldGenFlowers(Blocks.yellow_flower, BlockFlower$EnumFlowerType.DANDELION);
      this.l = new GeneratorBushFeature(Blocks.brown_mushroom);
      this.R = new GeneratorBushFeature(Blocks.red_mushroom);
      this.j = new WorldGenBigMushroom();
      this.B = new WorldGenReed();
      this.C = new WorldGenCactus();
      this.W = new WorldGenWaterlily();
      this.flowersPerChunk = 2;
      this.grassPerChunk = 1;
      this.w = 1;
      this.E = 3;
      this.s = 1;
      this.generateLakes = true;
   }

   public void decorate(World var1, Random var2, BiomeGenBase var3, BlockPos var4) {
      if (this.currentWorld != null) {
         throw new RuntimeException("Already decorating");
      } else {
         this.currentWorld = var1;
         String var6 = var1.getWorldInfo().getGeneratorOptions();
         if (var6 != null) {
            this.chunkProviderSettings = ChunkProviderSettings$Factory.jsonToFactory(var6).g();
         } else {
            this.chunkProviderSettings = ChunkProviderSettings$Factory.jsonToFactory("").g();
         }

         this.randomGenerator = var2;
         this.g = var4;
         this.a = new WorldGenMinable(Blocks.dirt.getDefaultState(), this.chunkProviderSettings.dirtSize);
         this.S = new WorldGenMinable(Blocks.gravel.getDefaultState(), this.chunkProviderSettings.gravelSize);
         this.P = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone$EnumType.GRANITE), this.chunkProviderSettings.M6);
         this.T = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone$EnumType.DIORITE), this.chunkProviderSettings.dioriteSize);
         this.o = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone$EnumType.ANDESITE), this.chunkProviderSettings.andesiteSize);
         this.I = new WorldGenMinable(Blocks.coal_ore.getDefaultState(), this.chunkProviderSettings.coalSize);
         this.Z = new WorldGenMinable(Blocks.iron_ore.getDefaultState(), this.chunkProviderSettings.ironSize);
         this.i = new WorldGenMinable(Blocks.gold_ore.getDefaultState(), this.chunkProviderSettings.goldSize);
         this.D = new WorldGenMinable(Blocks.redstone_ore.getDefaultState(), this.chunkProviderSettings.redstoneSize);
         this.O = new WorldGenMinable(Blocks.diamond_ore.getDefaultState(), this.chunkProviderSettings.diamondSize);
         this.r = new WorldGenMinable(Blocks.lapis_ore.getDefaultState(), this.chunkProviderSettings.lapisSize);
         this.genDecorations(var3);
         this.currentWorld = null;
         this.randomGenerator = null;
      }
   }

   public void genDecorations(BiomeGenBase var1) {
      this.generateOres();

      for(int var3 = 0; var3 < this.E; ++var3) {
         int var4 = this.randomGenerator.nextInt(16) + 8;
         int var5 = this.randomGenerator.nextInt(16) + 8;
         this.c.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.g.add(var4, 0, var5)));
      }

      for(int var12 = 0; var12 < this.s; ++var12) {
         int var15 = this.randomGenerator.nextInt(16) + 8;
         int var32 = this.randomGenerator.nextInt(16) + 8;
         this.b.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.g.add(var15, 0, var32)));
      }

      for(int var13 = 0; var13 < this.w; ++var13) {
         int var16 = this.randomGenerator.nextInt(16) + 8;
         int var33 = this.randomGenerator.nextInt(16) + 8;
         this.F.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.g.add(var16, 0, var33)));
      }

      int var14 = this.treesPerChunk;
      if (this.randomGenerator.nextInt(10) == 0) {
         ++var14;
      }

      for(int var17 = 0; var17 < var14; ++var17) {
         int var34 = this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(16) + 8;
         WorldGenAbstractTree var7 = var1.genBigTreeChance(this.randomGenerator);
         var7.I();
         BlockPos var8 = this.currentWorld.getHeight(this.g.add(var34, 0, var6));
         if (var7.generate(this.currentWorld, this.randomGenerator, var8)) {
            var7.C(this.currentWorld, this.randomGenerator, var8);
         }
      }

      for(int var18 = 0; var18 < this.u; ++var18) {
         int var35 = this.randomGenerator.nextInt(16) + 8;
         int var50 = this.randomGenerator.nextInt(16) + 8;
         this.j.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getHeight(this.g.add(var35, 0, var50)));
      }

      for(int var19 = 0; var19 < this.flowersPerChunk; ++var19) {
         int var36 = this.randomGenerator.nextInt(16) + 8;
         int var51 = this.randomGenerator.nextInt(16) + 8;
         int var65 = this.currentWorld.getHeight(this.g.add(var36, 0, var51)).getY() + 32;
         if (var65 > 0) {
            int var79 = this.randomGenerator.nextInt(var65);
            BlockPos var9 = this.g.add(var36, var79, var51);
            BlockFlower$EnumFlowerType var10 = var1.pickRandomFlower(this.randomGenerator, var9);
            BlockFlower var11 = var10.getBlockType().getBlock();
            if (var11.getMaterial() != Material.air) {
               this.yellowFlowerGen.setGeneratedBlock(var11, var10);
               this.yellowFlowerGen.generate(this.currentWorld, this.randomGenerator, var9);
            }
         }
      }

      for(int var20 = 0; var20 < this.grassPerChunk; ++var20) {
         int var37 = this.randomGenerator.nextInt(16) + 8;
         int var52 = this.randomGenerator.nextInt(16) + 8;
         int var66 = this.currentWorld.getHeight(this.g.add(var37, 0, var52)).getY() * 2;
         if (var66 > 0) {
            int var80 = this.randomGenerator.nextInt(var66);
            var1.getRandomWorldGenForGrass(this.randomGenerator).generate(this.currentWorld, this.randomGenerator, this.g.add(var37, var80, var52));
         }
      }

      for(int var21 = 0; var21 < this.deadBushPerChunk; ++var21) {
         int var38 = this.randomGenerator.nextInt(16) + 8;
         int var53 = this.randomGenerator.nextInt(16) + 8;
         int var67 = this.currentWorld.getHeight(this.g.add(var38, 0, var53)).getY() * 2;
         if (var67 > 0) {
            int var81 = this.randomGenerator.nextInt(var67);
            (new WorldGenDeadBush()).generate(this.currentWorld, this.randomGenerator, this.g.add(var38, var81, var53));
         }
      }

      for(int var22 = 0; var22 < this.L; ++var22) {
         int var39 = this.randomGenerator.nextInt(16) + 8;
         int var54 = this.randomGenerator.nextInt(16) + 8;
         int var68 = this.currentWorld.getHeight(this.g.add(var39, 0, var54)).getY() * 2;
         if (var68 > 0) {
            int var82 = this.randomGenerator.nextInt(var68);

            BlockPos var89;
            BlockPos var92;
            for(var89 = this.g.add(var39, var82, var54); var89.getY() > 0; var89 = var92) {
               var92 = var89.down();
               if (!this.currentWorld.isAirBlock(var92)) {
                  break;
               }
            }

            this.W.generate(this.currentWorld, this.randomGenerator, var89);
         }
      }

      for(int var23 = 0; var23 < this.mushroomsPerChunk; ++var23) {
         if (this.randomGenerator.nextInt(4) == 0) {
            int var40 = this.randomGenerator.nextInt(16) + 8;
            int var55 = this.randomGenerator.nextInt(16) + 8;
            BlockPos var69 = this.currentWorld.getHeight(this.g.add(var40, 0, var55));
            this.l.generate(this.currentWorld, this.randomGenerator, var69);
         }

         if (this.randomGenerator.nextInt(8) == 0) {
            int var41 = this.randomGenerator.nextInt(16) + 8;
            int var56 = this.randomGenerator.nextInt(16) + 8;
            int var70 = this.currentWorld.getHeight(this.g.add(var41, 0, var56)).getY() * 2;
            if (var70 > 0) {
               int var83 = this.randomGenerator.nextInt(var70);
               BlockPos var90 = this.g.add(var41, var83, var56);
               this.R.generate(this.currentWorld, this.randomGenerator, var90);
            }
         }
      }

      if (this.randomGenerator.nextInt(4) == 0) {
         int var24 = this.randomGenerator.nextInt(16) + 8;
         int var42 = this.randomGenerator.nextInt(16) + 8;
         int var57 = this.currentWorld.getHeight(this.g.add(var24, 0, var42)).getY() * 2;
         if (var57 > 0) {
            int var71 = this.randomGenerator.nextInt(var57);
            this.l.generate(this.currentWorld, this.randomGenerator, this.g.add(var24, var71, var42));
         }
      }

      if (this.randomGenerator.nextInt(8) == 0) {
         int var25 = this.randomGenerator.nextInt(16) + 8;
         int var43 = this.randomGenerator.nextInt(16) + 8;
         int var58 = this.currentWorld.getHeight(this.g.add(var25, 0, var43)).getY() * 2;
         if (var58 > 0) {
            int var72 = this.randomGenerator.nextInt(var58);
            this.R.generate(this.currentWorld, this.randomGenerator, this.g.add(var25, var72, var43));
         }
      }

      for(int var26 = 0; var26 < this.reedsPerChunk; ++var26) {
         int var44 = this.randomGenerator.nextInt(16) + 8;
         int var59 = this.randomGenerator.nextInt(16) + 8;
         int var73 = this.currentWorld.getHeight(this.g.add(var44, 0, var59)).getY() * 2;
         if (var73 > 0) {
            int var84 = this.randomGenerator.nextInt(var73);
            this.B.generate(this.currentWorld, this.randomGenerator, this.g.add(var44, var84, var59));
         }
      }

      for(int var27 = 0; var27 < 10; ++var27) {
         int var45 = this.randomGenerator.nextInt(16) + 8;
         int var60 = this.randomGenerator.nextInt(16) + 8;
         int var74 = this.currentWorld.getHeight(this.g.add(var45, 0, var60)).getY() * 2;
         if (var74 > 0) {
            int var85 = this.randomGenerator.nextInt(var74);
            this.B.generate(this.currentWorld, this.randomGenerator, this.g.add(var45, var85, var60));
         }
      }

      if (this.randomGenerator.nextInt(32) == 0) {
         int var28 = this.randomGenerator.nextInt(16) + 8;
         int var46 = this.randomGenerator.nextInt(16) + 8;
         int var61 = this.currentWorld.getHeight(this.g.add(var28, 0, var46)).getY() * 2;
         if (var61 > 0) {
            int var75 = this.randomGenerator.nextInt(var61);
            (new WorldGenPumpkin()).generate(this.currentWorld, this.randomGenerator, this.g.add(var28, var75, var46));
         }
      }

      for(int var29 = 0; var29 < this.cactiPerChunk; ++var29) {
         int var47 = this.randomGenerator.nextInt(16) + 8;
         int var62 = this.randomGenerator.nextInt(16) + 8;
         int var76 = this.currentWorld.getHeight(this.g.add(var47, 0, var62)).getY() * 2;
         if (var76 > 0) {
            int var86 = this.randomGenerator.nextInt(var76);
            this.C.generate(this.currentWorld, this.randomGenerator, this.g.add(var47, var86, var62));
         }
      }

      if (this.generateLakes) {
         for(int var30 = 0; var30 < 50; ++var30) {
            int var48 = this.randomGenerator.nextInt(16) + 8;
            int var63 = this.randomGenerator.nextInt(16) + 8;
            int var77 = this.randomGenerator.nextInt(248) + 8;
            if (var77 > 0) {
               int var87 = this.randomGenerator.nextInt(var77);
               BlockPos var91 = this.g.add(var48, var87, var63);
               (new WorldGenLiquids(Blocks.flowing_water)).generate(this.currentWorld, this.randomGenerator, var91);
            }
         }

         for(int var31 = 0; var31 < 20; ++var31) {
            int var49 = this.randomGenerator.nextInt(16) + 8;
            int var64 = this.randomGenerator.nextInt(16) + 8;
            int var78 = this.randomGenerator.nextInt(this.randomGenerator.nextInt(this.randomGenerator.nextInt(240) + 8) + 8);
            BlockPos var88 = this.g.add(var49, var78, var64);
            (new WorldGenLiquids(Blocks.flowing_lava)).generate(this.currentWorld, this.randomGenerator, var88);
         }
      }

   }

   public void genStandardOre1(int var1, WorldGenerator var2, int var3, int var4) {
      if (var4 < var3) {
         int var6 = var3;
         var3 = var4;
         var4 = var6;
      } else if (var4 == var3) {
         if (var3 < 255) {
            ++var4;
         } else {
            --var3;
         }
      }

      for(int var8 = 0; var8 < var1; ++var8) {
         BlockPos var7 = this.g.add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(var4 - var3) + var3, this.randomGenerator.nextInt(16));
         var2.generate(this.currentWorld, this.randomGenerator, var7);
      }

   }

   public void genStandardOre2(int var1, WorldGenerator var2, int var3, int var4) {
      for(int var6 = 0; var6 < var1; ++var6) {
         BlockPos var7 = this.g.add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(var4) + this.randomGenerator.nextInt(var4) + var3 - var4, this.randomGenerator.nextInt(16));
         var2.generate(this.currentWorld, this.randomGenerator, var7);
      }

   }

   public void generateOres() {
      this.genStandardOre1(this.chunkProviderSettings.dirtCount, this.a, this.chunkProviderSettings.dirtMinHeight, this.chunkProviderSettings.dirtMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.gravelCount, this.S, this.chunkProviderSettings.gravelMinHeight, this.chunkProviderSettings.gravelMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.y, this.T, this.chunkProviderSettings.dioriteMinHeight, this.chunkProviderSettings.dioriteMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.r, this.P, this.chunkProviderSettings.M5, this.chunkProviderSettings.graniteMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.andesiteCount, this.o, this.chunkProviderSettings.andesiteMinHeight, this.chunkProviderSettings.andesiteMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.coalCount, this.I, this.chunkProviderSettings.coalMinHeight, this.chunkProviderSettings.coalMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.ironCount, this.Z, this.chunkProviderSettings.ironMinHeight, this.chunkProviderSettings.ironMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.goldCount, this.i, this.chunkProviderSettings.b, this.chunkProviderSettings.goldMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.M9, this.D, this.chunkProviderSettings.redstoneMinHeight, this.chunkProviderSettings.redstoneMaxHeight);
      this.genStandardOre1(this.chunkProviderSettings.diamondCount, this.O, this.chunkProviderSettings.g, this.chunkProviderSettings.diamondMaxHeight);
      this.genStandardOre2(this.chunkProviderSettings.lapisCount, this.r, this.chunkProviderSettings.lapisMinHeight, this.chunkProviderSettings.x);
   }
}
