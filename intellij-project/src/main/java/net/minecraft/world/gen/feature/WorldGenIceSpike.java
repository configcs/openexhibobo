package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenIceSpike extends WorldGenerator {
   public boolean generate(World var1, Random var2, BlockPos var3) {
      while(var1.isAirBlock(var3) && var3.getY() > 2) {
         var3 = var3.down();
      }

      if (var1.getBlockState(var3).getBlock() != Blocks.snow) {
         return false;
      } else {
         var3 = var3.up(var2.nextInt(4));
         int var5 = var2.nextInt(4) + 7;
         int var6 = var5 / 4 + var2.nextInt(2);
         if (var6 > 1 && var2.nextInt(60) == 0) {
            var3 = var3.up(10 + var2.nextInt(30));
         }

         for(int var7 = 0; var7 < var5; ++var7) {
            float var8 = (1.0F - (float)var7 / (float)var5) * (float)var6;
            int var9 = MathHelper.ceilFloat(var8);

            for(int var10 = -var9; var10 <= var9; ++var10) {
               float var11 = (float)MathHelper.abs_int(var10) - 0.25F;

               for(int var12 = -var9; var12 <= var9; ++var12) {
                  float var13 = (float)MathHelper.abs_int(var12) - 0.25F;
                  if ((var10 == 0 && var12 == 0 || var11 * var11 + var13 * var13 <= var8 * var8) && (var10 != -var9 && var10 != var9 && var12 != -var9 && var12 != var9 || var2.nextFloat() <= 0.75F)) {
                     Block var14 = var1.getBlockState(var3.add(var10, var7, var12)).getBlock();
                     if (var14.getMaterial() == Material.air || var14 == Blocks.dirt || var14 == Blocks.snow || var14 == Blocks.ice) {
                        this.setBlockAndNotifyAdequately(var1, var3.add(var10, var7, var12), Blocks.packed_ice.getDefaultState());
                     }

                     if (var7 != 0 && var9 > 1) {
                        var14 = var1.getBlockState(var3.add(var10, -var7, var12)).getBlock();
                        if (var14.getMaterial() == Material.air || var14 == Blocks.dirt || var14 == Blocks.snow || var14 == Blocks.ice) {
                           this.setBlockAndNotifyAdequately(var1, var3.add(var10, -var7, var12), Blocks.packed_ice.getDefaultState());
                        }
                     }
                  }
               }
            }
         }

         int var16 = var6 - 1;
         if (var16 < 0) {
            var16 = 0;
         } else if (var16 > 1) {
            var16 = 1;
         }

         for(int var17 = -var16; var17 <= var16; ++var17) {
            for(int var18 = -var16; var18 <= var16; ++var18) {
               BlockPos var19 = var3.add(var17, -1, var18);
               int var20 = 50;
               if (Math.abs(var17) == 1 && Math.abs(var18) == 1) {
                  var20 = var2.nextInt(5);
               }

               while(var19.getY() > 50) {
                  Block var21 = var1.getBlockState(var19).getBlock();
                  if (var21.getMaterial() != Material.air && var21 != Blocks.dirt && var21 != Blocks.snow && var21 != Blocks.ice && var21 != Blocks.packed_ice) {
                     break;
                  }

                  this.setBlockAndNotifyAdequately(var1, var19, Blocks.packed_ice.getDefaultState());
                  var19 = var19.down();
                  --var20;
                  if (var20 <= 0) {
                     var19 = var19.down(var2.nextInt(5) + 1);
                     var20 = var2.nextInt(5);
                  }
               }
            }
         }

         return true;
      }
   }
}
