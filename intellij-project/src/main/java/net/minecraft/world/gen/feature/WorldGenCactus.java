package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenCactus extends WorldGenerator {
   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(int var5 = 0; var5 < 10; ++var5) {
         BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var6)) {
            int var7 = 1 + var2.nextInt(var2.nextInt(3) + 1);

            for(int var8 = 0; var8 < var7; ++var8) {
               if (Blocks.cactus.canBlockStay(var1, var6)) {
                  var1.setBlockState(var6.up(var8), Blocks.cactus.getDefaultState(), 2);
               }
            }
         }
      }

      return true;
   }
}
