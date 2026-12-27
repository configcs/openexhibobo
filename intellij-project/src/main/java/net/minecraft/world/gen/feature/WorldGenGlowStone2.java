package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenGlowStone2 extends WorldGenerator {
   public boolean generate(World var1, Random var2, BlockPos var3) {
      if (!var1.isAirBlock(var3)) {
         return false;
      } else if (var1.getBlockState(var3.up()).getBlock() != Blocks.netherrack) {
         return false;
      } else {
         var1.setBlockState(var3, Blocks.glowstone.getDefaultState(), 2);

         for(int var5 = 0; var5 < 1500; ++var5) {
            BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), -var2.nextInt(12), var2.nextInt(8) - var2.nextInt(8));
            if (var1.getBlockState(var6).getBlock().getMaterial() == Material.air) {
               int var7 = 0;

               for(EnumFacing var11 : EnumFacing.values()) {
                  if (var1.getBlockState(var6.offset(var11)).getBlock() == Blocks.glowstone) {
                     ++var7;
                  }

                  if (var7 > 1) {
                     break;
                  }
               }

               if (var7 == 1) {
                  var1.setBlockState(var6, Blocks.glowstone.getDefaultState(), 2);
               }
            }
         }

         return true;
      }
   }
}
