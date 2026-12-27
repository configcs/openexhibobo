package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockTallGrass$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenTallGrass extends WorldGenerator {
   public final IBlockState tallGrassState;

   public WorldGenTallGrass(BlockTallGrass$EnumType var1) {
      this.tallGrassState = Blocks.tallgrass.getDefaultState().withProperty(BlockTallGrass.TYPE, var1);
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      Block var5;
      while(((var5 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.air || var5.getMaterial() == Material.leaves) && var3.getY() > 0) {
         var3 = var3.down();
      }

      for(int var6 = 0; var6 < 128; ++var6) {
         BlockPos var7 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
         if (var1.isAirBlock(var7) && Blocks.tallgrass.canBlockStay(var1, var7, this.tallGrassState)) {
            var1.setBlockState(var7, this.tallGrassState, 2);
         }
      }

      return true;
   }
}
