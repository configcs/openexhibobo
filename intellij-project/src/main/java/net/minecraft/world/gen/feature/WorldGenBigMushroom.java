package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHugeMushroom;
import net.minecraft.block.BlockHugeMushroom$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;

public class WorldGenBigMushroom extends WorldGenerator {
   public Block mushroomType;

   public WorldGenBigMushroom(Block var1) {
      super(true);
      this.mushroomType = var1;
   }

   public WorldGenBigMushroom() {
      super(false);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      if (this.mushroomType == null) {
         this.mushroomType = var2.nextBoolean() ? Blocks.brown_mushroom_block : Blocks.red_mushroom_block;
      }

      int var5 = var2.nextInt(3) + 4;
      boolean var6 = true;
      if (var3.getY() >= 1 && var3.getY() + var5 + 1 < 256) {
         for(int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; ++var7) {
            byte var8 = 3;
            if (var7 <= var3.getY() + 3) {
               var8 = 0;
            }

            BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();

            for(int var10 = var3.getX() - var8; var10 <= var3.getX() + var8 && var6; ++var10) {
               for(int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8 && var6; ++var11) {
                  if (var7 >= 0 && var7 < 256) {
                     Block var12 = var1.getBlockState(var9.set(var10, var7, var11)).getBlock();
                     if (var12.getMaterial() != Material.air && var12.getMaterial() != Material.leaves) {
                        var6 = false;
                     }
                  } else {
                     var6 = false;
                  }
               }
            }
         }

         if (!var6) {
            return false;
         } else {
            Block var20 = var1.getBlockState(var3.down()).getBlock();
            if (var20 != Blocks.dirt && var20 != Blocks.grass && var20 != Blocks.mycelium) {
               return false;
            } else {
               int var21 = var3.getY() + var5;
               if (this.mushroomType == Blocks.red_mushroom_block) {
                  var21 = var3.getY() + var5 - 3;
               }

               for(int var22 = var21; var22 <= var3.getY() + var5; ++var22) {
                  int var24 = 1;
                  if (var22 < var3.getY() + var5) {
                     ++var24;
                  }

                  if (this.mushroomType == Blocks.brown_mushroom_block) {
                     var24 = 3;
                  }

                  int var26 = var3.getX() - var24;
                  int var27 = var3.getX() + var24;
                  int var13 = var3.getZ() - var24;
                  int var14 = var3.getZ() + var24;

                  for(int var15 = var26; var15 <= var27; ++var15) {
                     for(int var16 = var13; var16 <= var14; ++var16) {
                        int var17 = 5;
                        if (var15 == var26) {
                           --var17;
                        } else if (var15 == var27) {
                           ++var17;
                        }

                        if (var16 == var13) {
                           var17 -= 3;
                        } else if (var16 == var14) {
                           var17 += 3;
                        }

                        BlockHugeMushroom$EnumType var18 = BlockHugeMushroom$EnumType.byMetadata(var17);
                        if (this.mushroomType == Blocks.brown_mushroom_block || var22 < var3.getY() + var5) {
                           if ((var15 == var26 || var15 == var27) && (var16 == var13 || var16 == var14)) {
                              continue;
                           }

                           if (var15 == var3.getX() - (var24 - 1) && var16 == var13) {
                              var18 = BlockHugeMushroom$EnumType.NORTH_WEST;
                           }

                           if (var15 == var26 && var16 == var3.getZ() - (var24 - 1)) {
                              var18 = BlockHugeMushroom$EnumType.NORTH_WEST;
                           }

                           if (var15 == var3.getX() + (var24 - 1) && var16 == var13) {
                              var18 = BlockHugeMushroom$EnumType.NORTH_EAST;
                           }

                           if (var15 == var27 && var16 == var3.getZ() - (var24 - 1)) {
                              var18 = BlockHugeMushroom$EnumType.NORTH_EAST;
                           }

                           if (var15 == var3.getX() - (var24 - 1) && var16 == var14) {
                              var18 = BlockHugeMushroom$EnumType.SOUTH_WEST;
                           }

                           if (var15 == var26 && var16 == var3.getZ() + (var24 - 1)) {
                              var18 = BlockHugeMushroom$EnumType.SOUTH_WEST;
                           }

                           if (var15 == var3.getX() + (var24 - 1) && var16 == var14) {
                              var18 = BlockHugeMushroom$EnumType.SOUTH_EAST;
                           }

                           if (var15 == var27 && var16 == var3.getZ() + (var24 - 1)) {
                              var18 = BlockHugeMushroom$EnumType.SOUTH_EAST;
                           }
                        }

                        if (var18 == BlockHugeMushroom$EnumType.CENTER && var22 < var3.getY() + var5) {
                           var18 = BlockHugeMushroom$EnumType.ALL_INSIDE;
                        }

                        if (var3.getY() >= var3.getY() + var5 - 1 || var18 != BlockHugeMushroom$EnumType.ALL_INSIDE) {
                           BlockPos var19 = new BlockPos(var15, var22, var16);
                           if (!var1.getBlockState(var19).getBlock().a()) {
                              this.setBlockAndNotifyAdequately(var1, var19, this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, var18));
                           }
                        }
                     }
                  }
               }

               for(int var23 = 0; var23 < var5; ++var23) {
                  Block var25 = var1.getBlockState(var3.up(var23)).getBlock();
                  if (!var25.a()) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var23), this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, BlockHugeMushroom$EnumType.STEM));
                  }
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }
}
