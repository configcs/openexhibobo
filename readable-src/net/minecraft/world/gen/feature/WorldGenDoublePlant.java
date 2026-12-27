package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenDoublePlant extends WorldGenerator {
   public BlockDoublePlant$EnumPlantType q;

   public void setPlantType(BlockDoublePlant$EnumPlantType var1) {
      this.q = var1;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      boolean var5 = false;

      for(int var6 = 0; var6 < 64; ++var6) {
         BlockPos var7 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var7) && (!var1.provider.T() || var7.getY() < 254) && Blocks.double_plant.canPlaceBlockAt(var1, var7)) {
            Blocks.double_plant.placeAt(var1, var7, this.q, 2);
            var5 = true;
         }
      }

      return var5;
   }
}
