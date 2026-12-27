package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class WorldGenHugeTrees extends WorldGenAbstractTree {
   public final int f;
   public final IBlockState U;
   public final IBlockState w;
   public int W;

   public WorldGenHugeTrees(boolean var1, int var2, int var3, IBlockState var4, IBlockState var5) {
      super(var1);
      this.f = var2;
      this.W = var3;
      this.U = var4;
      this.w = var5;
   }

   public int M(Random var1) {
      int var2 = var1.nextInt(3) + this.f;
      if (this.W > 1) {
         var2 += var1.nextInt(this.W);
      }

      return var2;
   }

   public boolean A(World var1, BlockPos var2, int var3) {
      boolean var5 = true;
      if (var2.getY() >= 1 && var2.getY() + var3 + 1 <= 256) {
         for(int var6 = 0; var6 <= 1 + var3; ++var6) {
            byte var7 = 2;
            if (var6 == 0) {
               var7 = 1;
            } else if (var6 >= 1 + var3 - 2) {
               var7 = 2;
            }

            for(int var8 = -var7; var8 <= var7 && var5; ++var8) {
               for(int var9 = -var7; var9 <= var7 && var5; ++var9) {
                  if (var2.getY() + var6 < 0 || var2.getY() + var6 >= 256 || !this.G(var1.getBlockState(var2.add(var8, var6, var9)).getBlock())) {
                     var5 = false;
                  }
               }
            }
         }

         return var5;
      } else {
         return false;
      }
   }

   public boolean x(BlockPos var1, World var2) {
      BlockPos var3 = var1.down();
      Block var4 = var2.getBlockState(var3).getBlock();
      if ((var4 == Blocks.grass || var4 == Blocks.dirt) && var1.getY() >= 2) {
         this.r(var2, var3);
         this.r(var2, var3.east());
         this.r(var2, var3.south());
         this.r(var2, var3.south().east());
         return true;
      } else {
         return false;
      }
   }

   public boolean M(World var1, Random var2, BlockPos var3, int var4) {
      return this.A(var1, var3, var4) && this.x(var3, var1);
   }

   public void T(World var1, BlockPos var2, int var3) {
      int var5 = var3 * var3;

      for(int var6 = -var3; var6 <= var3 + 1; ++var6) {
         for(int var7 = -var3; var7 <= var3 + 1; ++var7) {
            int var8 = var6 - 1;
            int var9 = var7 - 1;
            if (var6 * var6 + var7 * var7 <= var5 || var8 * var8 + var9 * var9 <= var5 || var6 * var6 + var9 * var9 <= var5 || var8 * var8 + var7 * var7 <= var5) {
               BlockPos var10 = var2.add(var6, 0, var7);
               Material var11 = var1.getBlockState(var10).getBlock().getMaterial();
               if (var11 == Material.air || var11 == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var10, this.w);
               }
            }
         }
      }

   }

   public void R(World var1, BlockPos var2, int var3) {
      int var5 = var3 * var3;

      for(int var6 = -var3; var6 <= var3; ++var6) {
         for(int var7 = -var3; var7 <= var3; ++var7) {
            if (var6 * var6 + var7 * var7 <= var5) {
               BlockPos var8 = var2.add(var6, 0, var7);
               Material var9 = var1.getBlockState(var8).getBlock().getMaterial();
               if (var9 == Material.air || var9 == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var8, this.w);
               }
            }
         }
      }

   }
}
