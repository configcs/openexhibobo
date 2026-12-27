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

public class WorldGenCanopyTree extends WorldGenAbstractTree {
   public static final IBlockState C;
   public static final IBlockState k;

   public WorldGenCanopyTree(boolean var1) {
      super(var1);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(3) + var2.nextInt(2) + 6;
      int var6 = var3.getX();
      int var7 = var3.getY();
      int var8 = var3.getZ();
      if (var7 >= 1 && var7 + var5 + 1 < 256) {
         BlockPos var9 = var3.down();
         Block var10 = var1.getBlockState(var9).getBlock();
         if (var10 != Blocks.grass && var10 != Blocks.dirt) {
            return false;
         } else if (!this.K(var1, var3, var5)) {
            return false;
         } else {
            this.r(var1, var9);
            this.r(var1, var9.east());
            this.r(var1, var9.south());
            this.r(var1, var9.south().east());
            EnumFacing var11 = EnumFacing$Plane.HORIZONTAL.random(var2);
            int var12 = var5 - var2.nextInt(4);
            int var13 = 2 - var2.nextInt(3);
            int var14 = var6;
            int var15 = var8;
            int var16 = var7 + var5 - 1;

            for(int var17 = 0; var17 < var5; ++var17) {
               if (var17 >= var12 && var13 > 0) {
                  var14 += var11.G();
                  var15 += var11.m();
                  --var13;
               }

               int var18 = var7 + var17;
               BlockPos var19 = new BlockPos(var14, var18, var15);
               Material var20 = var1.getBlockState(var19).getBlock().getMaterial();
               if (var20 == Material.air || var20 == Material.leaves) {
                  this.O(var1, var19);
                  this.O(var1, var19.east());
                  this.O(var1, var19.south());
                  this.O(var1, var19.east().south());
               }
            }

            for(int var22 = -2; var22 <= 0; ++var22) {
               for(int var25 = -2; var25 <= 0; ++var25) {
                  byte var28 = -1;
                  this.V(var1, var14 + var22, var16 + var28, var15 + var25);
                  this.V(var1, 1 + var14 - var22, var16 + var28, var15 + var25);
                  this.V(var1, var14 + var22, var16 + var28, 1 + var15 - var25);
                  this.V(var1, 1 + var14 - var22, var16 + var28, 1 + var15 - var25);
                  if ((var22 > -2 || var25 > -1) && (var22 != -1 || var25 != -2)) {
                     var28 = 1;
                     this.V(var1, var14 + var22, var16 + var28, var15 + var25);
                     this.V(var1, 1 + var14 - var22, var16 + var28, var15 + var25);
                     this.V(var1, var14 + var22, var16 + var28, 1 + var15 - var25);
                     this.V(var1, 1 + var14 - var22, var16 + var28, 1 + var15 - var25);
                  }
               }
            }

            if (var2.nextBoolean()) {
               this.V(var1, var14, var16 + 2, var15);
               this.V(var1, var14 + 1, var16 + 2, var15);
               this.V(var1, var14 + 1, var16 + 2, var15 + 1);
               this.V(var1, var14, var16 + 2, var15 + 1);
            }

            for(int var23 = -3; var23 <= 4; ++var23) {
               for(int var26 = -3; var26 <= 4; ++var26) {
                  if ((var23 != -3 || var26 != -3) && (var23 != -3 || var26 != 4) && (var23 != 4 || var26 != -3) && (var23 != 4 || var26 != 4) && (Math.abs(var23) < 3 || Math.abs(var26) < 3)) {
                     this.V(var1, var14 + var23, var16, var15 + var26);
                  }
               }
            }

            for(int var24 = -1; var24 <= 2; ++var24) {
               for(int var27 = -1; var27 <= 2; ++var27) {
                  if ((var24 < 0 || var24 > 1 || var27 < 0 || var27 > 1) && var2.nextInt(3) <= 0) {
                     int var30 = var2.nextInt(3) + 2;

                     for(int var31 = 0; var31 < var30; ++var31) {
                        this.O(var1, new BlockPos(var6 + var24, var16 - var31 - 1, var8 + var27));
                     }

                     for(int var32 = -1; var32 <= 1; ++var32) {
                        for(int var21 = -1; var21 <= 1; ++var21) {
                           this.V(var1, var14 + var24 + var32, var16, var15 + var27 + var21);
                        }
                     }

                     for(int var33 = -2; var33 <= 2; ++var33) {
                        for(int var34 = -2; var34 <= 2; ++var34) {
                           if (Math.abs(var33) != 2 || Math.abs(var34) != 2) {
                              this.V(var1, var14 + var24 + var33, var16 - 1, var15 + var27 + var34);
                           }
                        }
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public boolean K(World var1, BlockPos var2, int var3) {
      int var5 = var2.getX();
      int var6 = var2.getY();
      int var7 = var2.getZ();
      BlockPos$MutableBlockPos var8 = new BlockPos$MutableBlockPos();

      for(int var9 = 0; var9 <= var3 + 1; ++var9) {
         byte var10 = 1;
         if (var9 == 0) {
            var10 = 0;
         }

         if (var9 >= var3 - 1) {
            var10 = 2;
         }

         for(int var11 = -var10; var11 <= var10; ++var11) {
            for(int var12 = -var10; var12 <= var10; ++var12) {
               if (!this.G(var1.getBlockState(var8.set(var5 + var11, var6 + var9, var7 + var12)).getBlock())) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public void O(World var1, BlockPos var2) {
      if (this.G(var1.getBlockState(var2).getBlock())) {
         this.setBlockAndNotifyAdequately(var1, var2, C);
      }

   }

   public void V(World var1, int var2, int var3, int var4) {
      BlockPos var5 = new BlockPos(var2, var3, var4);
      Block var6 = var1.getBlockState(var5).getBlock();
      if (var6.getMaterial() == Material.air) {
         this.setBlockAndNotifyAdequately(var1, var5, k);
      }

   }

   static {
      C = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks$EnumType.DARK_OAK);
      k = Blocks.leaves2.getDefaultState().withProperty(BlockNewLeaf.VARIANT, BlockPlanks$EnumType.DARK_OAK).withProperty(BlockLeaves.CHECK_DECAY, false);
   }
}
