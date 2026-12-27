package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenFire extends WorldGenerator {
   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(int var5 = 0; var5 < 64; ++var5) {
         BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var6) && var1.getBlockState(var6.down()).getBlock() == Blocks.netherrack) {
            var1.setBlockState(var6, Blocks.fire.getDefaultState(), 2);
         }
      }

      return true;
   }
}
