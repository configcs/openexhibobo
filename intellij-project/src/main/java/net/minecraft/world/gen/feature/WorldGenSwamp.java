package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;

public class WorldGenSwamp extends WorldGenAbstractTree {
   public static final IBlockState m;
   public static final IBlockState T;

   public WorldGenSwamp() {
      super(false);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5;
      for(var5 = var2.nextInt(4) + 5; var1.getBlockState(var3.down()).getBlock().getMaterial() == Material.water; var3 = var3.down()) {
      }

      boolean var6 = true;
      if (var3.getY() >= 1 && var3.getY() + var5 + 1 <= 256) {
         for(int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; ++var7) {
            byte var8 = 1;
            if (var7 == var3.getY()) {
               var8 = 0;
            }

            if (var7 >= var3.getY() + 1 + var5 - 2) {
               var8 = 3;
            }

            BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();

            for(int var10 = var3.getX() - var8; var10 <= var3.getX() + var8 && var6; ++var10) {
               for(int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8 && var6; ++var11) {
                  if (var7 >= 0 && var7 < 256) {
                     Block var12 = var1.getBlockState(var9.set(var10, var7, var11)).getBlock();
                     if (var12.getMaterial() != Material.air && var12.getMaterial() != Material.leaves) {
                        if (var12 != Blocks.water && var12 != Blocks.flowing_water) {
                           var6 = false;
                        } else if (var7 > var3.getY()) {
                           var6 = false;
                        }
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
            Block var18 = var1.getBlockState(var3.down()).getBlock();
            if ((var18 == Blocks.grass || var18 == Blocks.dirt) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());

               for(int var19 = var3.getY() - 3 + var5; var19 <= var3.getY() + var5; ++var19) {
                  int var22 = var19 - (var3.getY() + var5);
                  int var25 = 2 - var22 / 2;

                  for(int var27 = var3.getX() - var25; var27 <= var3.getX() + var25; ++var27) {
                     int var29 = var27 - var3.getX();

                     for(int var13 = var3.getZ() - var25; var13 <= var3.getZ() + var25; ++var13) {
                        int var14 = var13 - var3.getZ();
                        if (Math.abs(var29) != var25 || Math.abs(var14) != var25 || var2.nextInt(2) != 0 && var22 != 0) {
                           BlockPos var15 = new BlockPos(var27, var19, var13);
                           if (!var1.getBlockState(var15).getBlock().a()) {
                              this.setBlockAndNotifyAdequately(var1, var15, T);
                           }
                        }
                     }
                  }
               }

               for(int var20 = 0; var20 < var5; ++var20) {
                  Block var23 = var1.getBlockState(var3.up(var20)).getBlock();
                  if (var23.getMaterial() == Material.air || var23.getMaterial() == Material.leaves || var23 == Blocks.flowing_water || var23 == Blocks.water) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var20), m);
                  }
               }

               for(int var21 = var3.getY() - 3 + var5; var21 <= var3.getY() + var5; ++var21) {
                  int var24 = var21 - (var3.getY() + var5);
                  int var26 = 2 - var24 / 2;
                  BlockPos$MutableBlockPos var28 = new BlockPos$MutableBlockPos();

                  for(int var30 = var3.getX() - var26; var30 <= var3.getX() + var26; ++var30) {
                     for(int var31 = var3.getZ() - var26; var31 <= var3.getZ() + var26; ++var31) {
                        var28.set(var30, var21, var31);
                        if (var1.getBlockState(var28).getBlock().getMaterial() == Material.leaves) {
                           BlockPos var32 = var28.west();
                           BlockPos var33 = var28.east();
                           BlockPos var16 = var28.north();
                           BlockPos var17 = var28.south();
                           if (var2.nextInt(4) == 0 && var1.getBlockState(var32).getBlock().getMaterial() == Material.air) {
                              this.t(var1, var32, BlockVine.EAST);
                           }

                           if (var2.nextInt(4) == 0 && var1.getBlockState(var33).getBlock().getMaterial() == Material.air) {
                              this.t(var1, var33, BlockVine.WEST);
                           }

                           if (var2.nextInt(4) == 0 && var1.getBlockState(var16).getBlock().getMaterial() == Material.air) {
                              this.t(var1, var16, BlockVine.SOUTH);
                           }

                           if (var2.nextInt(4) == 0 && var1.getBlockState(var17).getBlock().getMaterial() == Material.air) {
                              this.t(var1, var17, BlockVine.NORTH);
                           }
                        }
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void t(World var1, BlockPos var2, PropertyBool var3) {
      IBlockState var5 = Blocks.vine.getDefaultState().withProperty(var3, true);
      this.setBlockAndNotifyAdequately(var1, var2, var5);
      int var6 = 4;

      for(BlockPos var7 = var2.down(); var1.getBlockState(var7).getBlock().getMaterial() == Material.air && var6 > 0; --var6) {
         this.setBlockAndNotifyAdequately(var1, var7, var5);
         var7 = var7.down();
      }

   }

   static {
      m = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.OAK);
      T = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.OAK).withProperty(BlockOldLeaf.CHECK_DECAY, false);
   }
}
