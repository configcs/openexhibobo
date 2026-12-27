package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDirt$DirtType;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaPineTree extends WorldGenHugeTrees {
   public static final IBlockState X;
   public static final IBlockState B;
   public static final IBlockState D;
   public boolean useBaseHeight;

   public WorldGenMegaPineTree(boolean var1, boolean var2) {
      super(var1, 13, 15, X, B);
      this.useBaseHeight = var2;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = this.M(var2);
      if (!this.M(var1, var2, var3, var5)) {
         return false;
      } else {
         this.L(var1, var3.getX(), var3.getZ(), var3.getY() + var5, 0, var2);

         for(int var6 = 0; var6 < var5; ++var6) {
            Block var7 = var1.getBlockState(var3.up(var6)).getBlock();
            if (var7.getMaterial() == Material.air || var7.getMaterial() == Material.leaves) {
               this.setBlockAndNotifyAdequately(var1, var3.up(var6), this.U);
            }

            if (var6 < var5 - 1) {
               var7 = var1.getBlockState(var3.add(1, var6, 0)).getBlock();
               if (var7.getMaterial() == Material.air || var7.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3.add(1, var6, 0), this.U);
               }

               var7 = var1.getBlockState(var3.add(1, var6, 1)).getBlock();
               if (var7.getMaterial() == Material.air || var7.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3.add(1, var6, 1), this.U);
               }

               var7 = var1.getBlockState(var3.add(0, var6, 1)).getBlock();
               if (var7.getMaterial() == Material.air || var7.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3.add(0, var6, 1), this.U);
               }
            }
         }

         return true;
      }
   }

   public void L(World var1, int var2, int var3, int var4, int var5, Random var6) {
      int var8 = var6.nextInt(5) + (this.useBaseHeight ? this.f : 3);
      int var9 = 0;

      for(int var10 = var4 - var8; var10 <= var4; ++var10) {
         int var11 = var4 - var10;
         int var12 = var5 + MathHelper.floorFloat((float)var11 / (float)var8 * 3.5F);
         this.T(var1, new BlockPos(var2, var10, var3), var12 + (var11 > 0 && var12 == var9 && (var10 & 1) == 0 ? 1 : 0));
         var9 = var12;
      }

   }

   public void C(World var1, Random var2, BlockPos var3) {
      this.c(var1, var3.west().north());
      this.c(var1, var3.east(2).north());
      this.c(var1, var3.west().south(2));
      this.c(var1, var3.east(2).south(2));

      for(int var5 = 0; var5 < 5; ++var5) {
         int var6 = var2.nextInt(64);
         int var7 = var6 % 8;
         int var8 = var6 / 8;
         if (var7 == 0 || var7 == 7 || var8 == 0 || var8 == 7) {
            this.c(var1, var3.add(-3 + var7, 0, -3 + var8));
         }
      }

   }

   public void c(World var1, BlockPos var2) {
      for(int var4 = -2; var4 <= 2; ++var4) {
         for(int var5 = -2; var5 <= 2; ++var5) {
            if (Math.abs(var4) != 2 || Math.abs(var5) != 2) {
               this.b(var1, var2.add(var4, 0, var5));
            }
         }
      }

   }

   public void b(World var1, BlockPos var2) {
      for(int var4 = 2; var4 >= -3; --var4) {
         BlockPos var5 = var2.up(var4);
         Block var6 = var1.getBlockState(var5).getBlock();
         if (var6 == Blocks.grass || var6 == Blocks.dirt) {
            this.setBlockAndNotifyAdequately(var1, var5, D);
            break;
         }

         if (var6.getMaterial() != Material.air && var4 < 0) {
            break;
         }
      }

   }

   static {
      X = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.SPRUCE);
      B = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.SPRUCE).withProperty(BlockLeaves.CHECK_DECAY, false);
      D = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.PODZOL);
   }
}
