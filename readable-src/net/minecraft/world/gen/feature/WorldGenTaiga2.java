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

public class WorldGenTaiga2 extends WorldGenAbstractTree {
   public static final IBlockState m;
   public static final IBlockState s;

   public WorldGenTaiga2(boolean var1) {
      super(var1);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(4) + 6;
      int var6 = 1 + var2.nextInt(2);
      int var7 = var5 - var6;
      int var8 = 2 + var2.nextInt(2);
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
                     Block var15 = var1.getBlockState(var12.set(var13, var10, var14)).getBlock();
                     if (var15.getMaterial() != Material.air && var15.getMaterial() != Material.leaves) {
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
            Block var21 = var1.getBlockState(var3.down()).getBlock();
            if ((var21 == Blocks.grass || var21 == Blocks.dirt || var21 == Blocks.farmland) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());
               int var23 = var2.nextInt(2);
               int var24 = 1;
               byte var25 = 0;

               for(int var26 = 0; var26 <= var7; ++var26) {
                  int var28 = var3.getY() + var5 - var26;

                  for(int var16 = var3.getX() - var23; var16 <= var3.getX() + var23; ++var16) {
                     int var17 = var16 - var3.getX();

                     for(int var18 = var3.getZ() - var23; var18 <= var3.getZ() + var23; ++var18) {
                        int var19 = var18 - var3.getZ();
                        if (Math.abs(var17) != var23 || Math.abs(var19) != var23 || var23 <= 0) {
                           BlockPos var20 = new BlockPos(var16, var28, var18);
                           if (!var1.getBlockState(var20).getBlock().a()) {
                              this.setBlockAndNotifyAdequately(var1, var20, s);
                           }
                        }
                     }
                  }

                  if (var23 >= var24) {
                     var23 = var25;
                     var25 = 1;
                     ++var24;
                     if (var24 > var8) {
                        var24 = var8;
                     }
                  } else {
                     ++var23;
                  }
               }

               int var27 = var2.nextInt(3);

               for(int var29 = 0; var29 < var5 - var27; ++var29) {
                  Block var30 = var1.getBlockState(var3.up(var29)).getBlock();
                  if (var30.getMaterial() == Material.air || var30.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var29), m);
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
      m = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.SPRUCE);
      s = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);
   }
}
