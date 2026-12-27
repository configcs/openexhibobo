package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;

public class WorldGenForest extends WorldGenAbstractTree {
   public static final IBlockState P;
   public static final IBlockState F;
   public boolean useExtraRandomHeight;

   public WorldGenForest(boolean var1, boolean var2) {
      super(var1);
      this.useExtraRandomHeight = var2;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(3) + 5;
      if (this.useExtraRandomHeight) {
         var5 += var2.nextInt(7);
      }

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
            Block var17 = var1.getBlockState(var3.down()).getBlock();
            if ((var17 == Blocks.grass || var17 == Blocks.dirt || var17 == Blocks.farmland) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());

               for(int var18 = var3.getY() - 3 + var5; var18 <= var3.getY() + var5; ++var18) {
                  int var20 = var18 - (var3.getY() + var5);
                  int var22 = 1 - var20 / 2;

                  for(int var23 = var3.getX() - var22; var23 <= var3.getX() + var22; ++var23) {
                     int var12 = var23 - var3.getX();

                     for(int var13 = var3.getZ() - var22; var13 <= var3.getZ() + var22; ++var13) {
                        int var14 = var13 - var3.getZ();
                        if (Math.abs(var12) != var22 || Math.abs(var14) != var22 || var2.nextInt(2) != 0 && var20 != 0) {
                           BlockPos var15 = new BlockPos(var23, var18, var13);
                           Block var16 = var1.getBlockState(var15).getBlock();
                           if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
                              this.setBlockAndNotifyAdequately(var1, var15, F);
                           }
                        }
                     }
                  }
               }

               for(int var19 = 0; var19 < var5; ++var19) {
                  Block var21 = var1.getBlockState(var3.up(var19)).getBlock();
                  if (var21.getMaterial() == Material.air || var21.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var19), P);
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

   static {
      P = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.BIRCH);
      F = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.BIRCH).withProperty(BlockOldLeaf.CHECK_DECAY, false);
   }
}
