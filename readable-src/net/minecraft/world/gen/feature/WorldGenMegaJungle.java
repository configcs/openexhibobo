package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockVine;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaJungle extends WorldGenHugeTrees {
   public WorldGenMegaJungle(boolean var1, int var2, int var3, IBlockState var4, IBlockState var5) {
      super(var1, var2, var3, var4, var5);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = this.M(var2);
      if (!this.M(var1, var2, var3, var5)) {
         return false;
      } else {
         this.K(var1, var3.up(var5), 2);

         for(int var6 = var3.getY() + var5 - 2 - var2.nextInt(4); var6 > var3.getY() + var5 / 2; var6 -= 2 + var2.nextInt(4)) {
            float var7 = var2.nextFloat() * (float)Math.PI * 2.0F;
            int var8 = var3.getX() + (int)(0.5F + MathHelper.cos(var7) * 4.0F);
            int var9 = var3.getZ() + (int)(0.5F + MathHelper.sin(var7) * 4.0F);

            for(int var10 = 0; var10 < 5; ++var10) {
               var8 = var3.getX() + (int)(1.5F + MathHelper.cos(var7) * (float)var10);
               var9 = var3.getZ() + (int)(1.5F + MathHelper.sin(var7) * (float)var10);
               this.setBlockAndNotifyAdequately(var1, new BlockPos(var8, var6 - 3 + var10 / 2, var9), this.U);
            }

            int var18 = 1 + var2.nextInt(2);
            int var11 = var6;

            for(int var12 = var6 - var18; var12 <= var11; ++var12) {
               int var13 = var12 - var11;
               this.R(var1, new BlockPos(var8, var12, var9), 1 - var13);
            }
         }

         for(int var14 = 0; var14 < var5; ++var14) {
            BlockPos var15 = var3.up(var14);
            if (this.G(var1.getBlockState(var15).getBlock())) {
               this.setBlockAndNotifyAdequately(var1, var15, this.U);
               if (var14 > 0) {
                  this.q(var1, var2, var15.west(), BlockVine.EAST);
                  this.q(var1, var2, var15.north(), BlockVine.SOUTH);
               }
            }

            if (var14 < var5 - 1) {
               BlockPos var16 = var15.east();
               if (this.G(var1.getBlockState(var16).getBlock())) {
                  this.setBlockAndNotifyAdequately(var1, var16, this.U);
                  if (var14 > 0) {
                     this.q(var1, var2, var16.east(), BlockVine.WEST);
                     this.q(var1, var2, var16.north(), BlockVine.SOUTH);
                  }
               }

               BlockPos var17 = var15.south().east();
               if (this.G(var1.getBlockState(var17).getBlock())) {
                  this.setBlockAndNotifyAdequately(var1, var17, this.U);
                  if (var14 > 0) {
                     this.q(var1, var2, var17.east(), BlockVine.WEST);
                     this.q(var1, var2, var17.south(), BlockVine.NORTH);
                  }
               }

               BlockPos var19 = var15.south();
               if (this.G(var1.getBlockState(var19).getBlock())) {
                  this.setBlockAndNotifyAdequately(var1, var19, this.U);
                  if (var14 > 0) {
                     this.q(var1, var2, var19.west(), BlockVine.EAST);
                     this.q(var1, var2, var19.south(), BlockVine.NORTH);
                  }
               }
            }
         }

         return true;
      }
   }

   public void q(World var1, Random var2, BlockPos var3, PropertyBool var4) {
      if (var2.nextInt(3) > 0 && var1.isAirBlock(var3)) {
         this.setBlockAndNotifyAdequately(var1, var3, Blocks.vine.getDefaultState().withProperty(var4, true));
      }

   }

   public void K(World var1, BlockPos var2, int var3) {
      byte var5 = 2;

      for(int var6 = -var5; var6 <= 0; ++var6) {
         this.T(var1, var2.up(var6), var3 + 1 - var6);
      }

   }
}
