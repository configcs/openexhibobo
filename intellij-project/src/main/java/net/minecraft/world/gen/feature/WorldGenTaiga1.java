package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;

public class WorldGenTaiga1 extends WorldGenAbstractTree {
   public static final IBlockState L;
   public static final IBlockState W;

   public WorldGenTaiga1() {
      super(false);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(5) + 7;
      int var6 = var5 - var2.nextInt(2) - 3;
      int var7 = var5 - var6;
      int var8 = 1 + var2.nextInt(var7 + 1);
      boolean var9 = true;
      if (var3.getY() >= 1 && var3.getY() + var5 + 1 <= 256) {
         for(int var10 = var3.getY(); var10 <= var3.getY() + 1 + var5 && var9; ++var10) {
            int var11 = 1;
            if (var10 - var3.getY() < var6) {
               var11 = 0;
            } else {
               var11 = var8;
            }

            BlockPos$MutableBlockPos var12 = new BlockPos$MutableBlockPos();

            for(int var13 = var3.getX() - var11; var13 <= var3.getX() + var11 && var9; ++var13) {
               for(int var14 = var3.getZ() - var11; var14 <= var3.getZ() + var11 && var9; ++var14) {
                  if (var10 >= 0 && var10 < 256) {
                     if (!this.G(var1.getBlockState(var12.set(var13, var10, var14)).getBlock())) {
                        var9 = false;
                     }
                  } else {
                     var9 = false;
                  }
               }
            }
         }

         if (!var9) {
            return false;
         } else {
            Block var18 = var1.getBlockState(var3.down()).getBlock();
            if ((var18 == Blocks.grass || var18 == Blocks.dirt) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());
               int var20 = 0;

               for(int var21 = var3.getY() + var5; var21 >= var3.getY() + var6; --var21) {
                  for(int var23 = var3.getX() - var20; var23 <= var3.getX() + var20; ++var23) {
                     int var25 = var23 - var3.getX();

                     for(int var15 = var3.getZ() - var20; var15 <= var3.getZ() + var20; ++var15) {
                        int var16 = var15 - var3.getZ();
                        if (Math.abs(var25) != var20 || Math.abs(var16) != var20 || var20 <= 0) {
                           BlockPos var17 = new BlockPos(var23, var21, var15);
                           if (!var1.getBlockState(var17).getBlock().a()) {
                              this.setBlockAndNotifyAdequately(var1, var17, W);
                           }
                        }
                     }
                  }

                  if (var20 >= 1 && var21 == var3.getY() + var6 + 1) {
                     --var20;
                  } else if (var20 < var8) {
                     ++var20;
                  }
               }

               for(int var22 = 0; var22 < var5 - 1; ++var22) {
                  Block var24 = var1.getBlockState(var3.up(var22)).getBlock();
                  if (var24.getMaterial() == Material.air || var24.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var22), L);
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
      L = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.SPRUCE);
      W = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);
   }
}
