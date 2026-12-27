package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class WorldGenLakes extends WorldGenerator {
   public Block block;

   public WorldGenLakes(Block var1) {
      this.block = var1;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(var3 = var3.add(-8, 0, -8); var3.getY() > 5 && var1.isAirBlock(var3); var3 = var3.down()) {
      }

      if (var3.getY() <= 4) {
         return false;
      } else {
         var3 = var3.down(4);
         boolean[] var5 = new boolean[2048];
         int var6 = var2.nextInt(4) + 4;

         for(int var7 = 0; var7 < var6; ++var7) {
            double var8 = var2.nextDouble() * (double)6.0F + (double)3.0F;
            double var10 = var2.nextDouble() * (double)4.0F + (double)2.0F;
            double var12 = var2.nextDouble() * (double)6.0F + (double)3.0F;
            double var14 = var2.nextDouble() * ((double)16.0F - var8 - (double)2.0F) + (double)1.0F + var8 / (double)2.0F;
            double var16 = var2.nextDouble() * ((double)8.0F - var10 - (double)4.0F) + (double)2.0F + var10 / (double)2.0F;
            double var18 = var2.nextDouble() * ((double)16.0F - var12 - (double)2.0F) + (double)1.0F + var12 / (double)2.0F;

            for(int var20 = 1; var20 < 15; ++var20) {
               for(int var21 = 1; var21 < 15; ++var21) {
                  for(int var22 = 1; var22 < 7; ++var22) {
                     double var23 = ((double)var20 - var14) / (var8 / (double)2.0F);
                     double var25 = ((double)var22 - var16) / (var10 / (double)2.0F);
                     double var27 = ((double)var21 - var18) / (var12 / (double)2.0F);
                     double var29 = var23 * var23 + var25 * var25 + var27 * var27;
                     if (var29 < (double)1.0F) {
                        var5[(var20 * 16 + var21) * 8 + var22] = true;
                     }
                  }
               }
            }
         }

         for(int var33 = 0; var33 < 16; ++var33) {
            for(int var38 = 0; var38 < 16; ++var38) {
               for(int var9 = 0; var9 < 8; ++var9) {
                  boolean var47 = !var5[(var33 * 16 + var38) * 8 + var9] && (var33 < 15 && var5[((var33 + 1) * 16 + var38) * 8 + var9] || var33 > 0 && var5[((var33 - 1) * 16 + var38) * 8 + var9] || var38 < 15 && var5[(var33 * 16 + var38 + 1) * 8 + var9] || var38 > 0 && var5[(var33 * 16 + (var38 - 1)) * 8 + var9] || var9 < 7 && var5[(var33 * 16 + var38) * 8 + var9 + 1] || var9 > 0 && var5[(var33 * 16 + var38) * 8 + (var9 - 1)]);
                  if (var47) {
                     Material var11 = var1.getBlockState(var3.add(var33, var9, var38)).getBlock().getMaterial();
                     if (var9 >= 4 && var11.isLiquid()) {
                        return false;
                     }

                     if (var9 < 4 && !var11.isSolid() && var1.getBlockState(var3.add(var33, var9, var38)).getBlock() != this.block) {
                        return false;
                     }
                  }
               }
            }
         }

         for(int var34 = 0; var34 < 16; ++var34) {
            for(int var39 = 0; var39 < 16; ++var39) {
               for(int var43 = 0; var43 < 8; ++var43) {
                  if (var5[(var34 * 16 + var39) * 8 + var43]) {
                     var1.setBlockState(var3.add(var34, var43, var39), var43 >= 4 ? Blocks.air.getDefaultState() : this.block.getDefaultState(), 2);
                  }
               }
            }
         }

         for(int var35 = 0; var35 < 16; ++var35) {
            for(int var40 = 0; var40 < 16; ++var40) {
               for(int var44 = 4; var44 < 8; ++var44) {
                  if (var5[(var35 * 16 + var40) * 8 + var44]) {
                     BlockPos var48 = var3.add(var35, var44 - 1, var40);
                     if (var1.getBlockState(var48).getBlock() == Blocks.dirt && var1.getLightFor(EnumSkyBlock.SKY, var3.add(var35, var44, var40)) > 0) {
                        BiomeGenBase var50 = var1.getBiomeGenForCoords(var48);
                        if (var50.topBlock.getBlock() == Blocks.mycelium) {
                           var1.setBlockState(var48, Blocks.mycelium.getDefaultState(), 2);
                        } else {
                           var1.setBlockState(var48, Blocks.grass.getDefaultState(), 2);
                        }
                     }
                  }
               }
            }
         }

         if (this.block.getMaterial() == Material.lava) {
            for(int var36 = 0; var36 < 16; ++var36) {
               for(int var41 = 0; var41 < 16; ++var41) {
                  for(int var45 = 0; var45 < 8; ++var45) {
                     boolean var49 = !var5[(var36 * 16 + var41) * 8 + var45] && (var36 < 15 && var5[((var36 + 1) * 16 + var41) * 8 + var45] || var36 > 0 && var5[((var36 - 1) * 16 + var41) * 8 + var45] || var41 < 15 && var5[(var36 * 16 + var41 + 1) * 8 + var45] || var41 > 0 && var5[(var36 * 16 + (var41 - 1)) * 8 + var45] || var45 < 7 && var5[(var36 * 16 + var41) * 8 + var45 + 1] || var45 > 0 && var5[(var36 * 16 + var41) * 8 + (var45 - 1)]);
                     if (var49 && (var45 < 4 || var2.nextInt(2) != 0) && var1.getBlockState(var3.add(var36, var45, var41)).getBlock().getMaterial().isSolid()) {
                        var1.setBlockState(var3.add(var36, var45, var41), Blocks.stone.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         if (this.block.getMaterial() == Material.water) {
            for(int var37 = 0; var37 < 16; ++var37) {
               for(int var42 = 0; var42 < 16; ++var42) {
                  byte var46 = 4;
                  if (var1.s(var3.add(var37, var46, var42))) {
                     var1.setBlockState(var3.add(var37, var46, var42), Blocks.ice.getDefaultState(), 2);
                  }
               }
            }
         }

         return true;
      }
   }
}
