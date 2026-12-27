package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenBlockBlob extends WorldGenerator {
   public final Block O;
   public final int k;

   public WorldGenBlockBlob(Block var1, int var2) {
      super(false);
      this.O = var1;
      this.k = var2;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      while(true) {
         label50: {
            if (var3.getY() > 3) {
               if (var1.isAirBlock(var3.down())) {
                  break label50;
               }

               Block var5 = var1.getBlockState(var3.down()).getBlock();
               if (var5 != Blocks.grass && var5 != Blocks.dirt && var5 != Blocks.stone) {
                  break label50;
               }
            }

            if (var3.getY() <= 3) {
               return false;
            }

            int var13 = this.k;

            for(int var6 = 0; var13 >= 0 && var6 < 3; ++var6) {
               int var7 = var13 + var2.nextInt(2);
               int var8 = var13 + var2.nextInt(2);
               int var9 = var13 + var2.nextInt(2);
               float var10 = (float)(var7 + var8 + var9) * 0.333F + 0.5F;

               for(BlockPos var12 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBox(var3.add(-var7, -var8, -var9), var3.add(var7, var8, var9)))) {
                  if (var12.distanceSq(var3) <= (double)(var10 * var10)) {
                     var1.setBlockState(var12, this.O.getDefaultState(), 4);
                  }
               }

               var3 = var3.add(-(var13 + 1) + var2.nextInt(2 + var13 * 2), 0 - var2.nextInt(2), -(var13 + 1) + var2.nextInt(2 + var13 * 2));
            }

            return true;
         }

         var3 = var3.down();
      }
   }
}
