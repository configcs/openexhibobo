package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenIcePath extends WorldGenerator {
   public Block block;
   public int basePathWidth;

   public WorldGenIcePath(int var1) {
      this.block = Blocks.packed_ice;
      this.basePathWidth = var1;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      while(var1.isAirBlock(var3) && var3.getY() > 2) {
         var3 = var3.down();
      }

      if (var1.getBlockState(var3).getBlock() != Blocks.snow) {
         return false;
      } else {
         int var5 = var2.nextInt(this.basePathWidth - 2) + 2;
         byte var6 = 1;

         for(int var7 = var3.getX() - var5; var7 <= var3.getX() + var5; ++var7) {
            for(int var8 = var3.getZ() - var5; var8 <= var3.getZ() + var5; ++var8) {
               int var9 = var7 - var3.getX();
               int var10 = var8 - var3.getZ();
               if (var9 * var9 + var10 * var10 <= var5 * var5) {
                  for(int var11 = var3.getY() - var6; var11 <= var3.getY() + var6; ++var11) {
                     BlockPos var12 = new BlockPos(var7, var11, var8);
                     Block var13 = var1.getBlockState(var12).getBlock();
                     if (var13 == Blocks.dirt || var13 == Blocks.snow || var13 == Blocks.ice) {
                        var1.setBlockState(var12, this.block.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         return true;
      }
   }
}
