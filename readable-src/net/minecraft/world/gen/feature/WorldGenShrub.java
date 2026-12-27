package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenShrub extends WorldGenTrees {
   public final IBlockState leavesMetadata;
   public final IBlockState woodMetadata;

   public WorldGenShrub(IBlockState var1, IBlockState var2) {
      super(false);
      this.woodMetadata = var1;
      this.leavesMetadata = var2;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      Block var5;
      while(((var5 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.air || var5.getMaterial() == Material.leaves) && var3.getY() > 0) {
         var3 = var3.down();
      }

      Block var6 = var1.getBlockState(var3).getBlock();
      if (var6 == Blocks.dirt || var6 == Blocks.grass) {
         var3 = var3.up();
         this.setBlockAndNotifyAdequately(var1, var3, this.woodMetadata);

         for(int var7 = var3.getY(); var7 <= var3.getY() + 2; ++var7) {
            int var8 = var7 - var3.getY();
            int var9 = 2 - var8;

            for(int var10 = var3.getX() - var9; var10 <= var3.getX() + var9; ++var10) {
               int var11 = var10 - var3.getX();

               for(int var12 = var3.getZ() - var9; var12 <= var3.getZ() + var9; ++var12) {
                  int var13 = var12 - var3.getZ();
                  if (Math.abs(var11) != var9 || Math.abs(var13) != var9 || var2.nextInt(2) != 0) {
                     BlockPos var14 = new BlockPos(var10, var7, var12);
                     if (!var1.getBlockState(var14).getBlock().a()) {
                        this.setBlockAndNotifyAdequately(var1, var14, this.leavesMetadata);
                     }
                  }
               }
            }
         }
      }

      return true;
   }
}
