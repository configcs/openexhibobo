package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenReed extends WorldGenerator {
   public boolean generate(World var1, Random var2, BlockPos var3) {
      for(int var5 = 0; var5 < 20; ++var5) {
         BlockPos var6 = var3.add(var2.nextInt(4) - var2.nextInt(4), 0, var2.nextInt(4) - var2.nextInt(4));
         if (var1.isAirBlock(var6)) {
            BlockPos var7 = var6.down();
            if (var1.getBlockState(var7.west()).getBlock().getMaterial() == Material.water || var1.getBlockState(var7.east()).getBlock().getMaterial() == Material.water || var1.getBlockState(var7.north()).getBlock().getMaterial() == Material.water || var1.getBlockState(var7.south()).getBlock().getMaterial() == Material.water) {
               int var8 = 2 + var2.nextInt(var2.nextInt(3) + 1);

               for(int var9 = 0; var9 < var8; ++var9) {
                  if (Blocks.reeds.canBlockStay(var1, var6)) {
                     var1.setBlockState(var6.up(var9), Blocks.reeds.getDefaultState(), 2);
                  }
               }
            }
         }
      }

      return true;
   }
}
