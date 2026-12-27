package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.BlockBush;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class GeneratorBushFeature extends WorldGenerator {
   public BlockBush g;

   public GeneratorBushFeature(BlockBush var1) {
      this.g = var1;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(int var5 = 0; var5 < 64; ++var5) {
         BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var6) && (!var1.provider.T() || var6.getY() < 255) && this.g.canBlockStay(var1, var6, this.g.getDefaultState())) {
            var1.setBlockState(var6, this.g.getDefaultState(), 2);
         }
      }

      return true;
   }
}
