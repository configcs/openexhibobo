package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenFlowers extends WorldGenerator {
   public BlockFlower flower;
   public IBlockState v;

   public WorldGenFlowers(BlockFlower var1, BlockFlower$EnumFlowerType var2) {
      this.setGeneratedBlock(var1, var2);
   }

   public void setGeneratedBlock(BlockFlower var1, BlockFlower$EnumFlowerType var2) {
      this.flower = var1;
      this.v = var1.getDefaultState().withProperty(var1.getTypeProperty(), var2);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(int var5 = 0; var5 < 64; ++var5) {
         BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var6) && (!var1.provider.T() || var6.getY() < 255) && this.flower.canBlockStay(var1, var6, this.v)) {
            var1.setBlockState(var6, this.v, 2);
         }
      }

      return true;
   }
}
