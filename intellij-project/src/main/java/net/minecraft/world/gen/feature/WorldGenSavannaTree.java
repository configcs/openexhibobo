package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockNewLeaf;
import net.minecraft.block.BlockNewLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public class WorldGenSavannaTree extends WorldGenAbstractTree {
   public static final IBlockState E;
   public static final IBlockState H;

   public WorldGenSavannaTree(boolean var1) {
      super(var1);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(3) + var2.nextInt(3) + 5;
      boolean var6 = true;
      if (var3.getY() >= 1 && var3.getY() + var5 + 1 <= 256) {
         for(int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; ++var7) {
            byte var8 = 1;
            if (var7 == var3.getY()) {
               var8 = 0;
            }

            if (var7 >= var3.getY() + 1 + var5 - 2) {
               var8 = 2;
            }

            BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();

            for(int var10 = var3.getX() - var8; var10 <= var3.getX() + var8 && var6; ++var10) {
               for(int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8 && var6; ++var11) {
                  if (var7 >= 0 && var7 < 256) {
                     if (!this.G(var1.getBlockState(var9.set(var10, var7, var11)).getBlock())) {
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
            Block var22 = var1.getBlockState(var3.down()).getBlock();
            if ((var22 == Blocks.grass || var22 == Blocks.dirt) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());
               EnumFacing var23 = EnumFacing$Plane.HORIZONTAL.random(var2);
               int var24 = var5 - var2.nextInt(4) - 1;
               int var25 = 3 - var2.nextInt(3);
               int var26 = var3.getX();
               int var12 = var3.getZ();
               int var13 = 0;

               for(int var14 = 0; var14 < var5; ++var14) {
                  int var15 = var3.getY() + var14;
                  if (var14 >= var24 && var25 > 0) {
                     var26 += var23.G();
                     var12 += var23.m();
                     --var25;
                  }

                  BlockPos var16 = new BlockPos(var26, var15, var12);
                  Material var17 = var1.getBlockState(var16).getBlock().getMaterial();
                  if (var17 == Material.air || var17 == Material.leaves) {
                     this.R(var1, var16);
                     var13 = var15;
                  }
               }

               BlockPos var30 = new BlockPos(var26, var13, var12);

               for(int var32 = -3; var32 <= 3; ++var32) {
                  for(int var35 = -3; var35 <= 3; ++var35) {
                     if (Math.abs(var32) != 3 || Math.abs(var35) != 3) {
                        this.M(var1, var30.add(var32, 0, var35));
                     }
                  }
               }

               var30 = var30.up();

               for(int var33 = -1; var33 <= 1; ++var33) {
                  for(int var36 = -1; var36 <= 1; ++var36) {
                     this.M(var1, var30.add(var33, 0, var36));
                  }
               }

               this.M(var1, var30.east(2));
               this.M(var1, var30.west(2));
               this.M(var1, var30.south(2));
               this.M(var1, var30.north(2));
               var26 = var3.getX();
               var12 = var3.getZ();
               EnumFacing var34 = EnumFacing$Plane.HORIZONTAL.random(var2);
               if (var34 != var23) {
                  int var37 = var24 - var2.nextInt(2) - 1;
                  int var38 = 1 + var2.nextInt(3);
                  var13 = 0;

                  for(int var18 = var37; var18 < var5 && var38 > 0; --var38) {
                     if (var18 >= 1) {
                        int var19 = var3.getY() + var18;
                        var26 += var34.G();
                        var12 += var34.m();
                        BlockPos var20 = new BlockPos(var26, var19, var12);
                        Material var21 = var1.getBlockState(var20).getBlock().getMaterial();
                        if (var21 == Material.air || var21 == Material.leaves) {
                           this.R(var1, var20);
                           var13 = var19;
                        }
                     }

                     ++var18;
                  }

                  if (var13 > 0) {
                     BlockPos var39 = new BlockPos(var26, var13, var12);

                     for(int var41 = -2; var41 <= 2; ++var41) {
                        for(int var43 = -2; var43 <= 2; ++var43) {
                           if (Math.abs(var41) != 2 || Math.abs(var43) != 2) {
                              this.M(var1, var39.add(var41, 0, var43));
                           }
                        }
                     }

                     var39 = var39.up();

                     for(int var42 = -1; var42 <= 1; ++var42) {
                        for(int var44 = -1; var44 <= 1; ++var44) {
                           this.M(var1, var39.add(var42, 0, var44));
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

   public void R(World var1, BlockPos var2) {
      this.setBlockAndNotifyAdequately(var1, var2, E);
   }

   public void M(World var1, BlockPos var2) {
      Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
      if (var3 == Material.air || var3 == Material.leaves) {
         this.setBlockAndNotifyAdequately(var1, var2, H);
      }

   }

   static {
      E = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks$EnumType.ACACIA);
      H = Blocks.leaves2.getDefaultState().withProperty(BlockNewLeaf.VARIANT, BlockPlanks$EnumType.ACACIA).withProperty(BlockLeaves.CHECK_DECAY, false);
   }
}
