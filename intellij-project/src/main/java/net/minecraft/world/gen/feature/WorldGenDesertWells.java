package net.minecraft.world.gen.feature;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSand$EnumType;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSlab$EnumBlockHalf;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.block.BlockStoneSlab$EnumType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public class WorldGenDesertWells extends WorldGenerator {
   public static final BlockStateHelper g;
   public final IBlockState l;
   public final IBlockState K;
   public final IBlockState w;

   public WorldGenDesertWells() {
      this.l = Blocks.stone_slab.getDefaultState().withProperty(BlockStoneSlab.VARIANT, BlockStoneSlab$EnumType.SAND).withProperty(BlockSlab.HALF, BlockSlab$EnumBlockHalf.BOTTOM);
      this.K = Blocks.sandstone.getDefaultState();
      this.w = Blocks.flowing_water.getDefaultState();
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      while(var1.isAirBlock(var3) && var3.getY() > 2) {
         var3 = var3.down();
      }

      if (!g.apply(var1.getBlockState(var3))) {
         return false;
      } else {
         for(int var5 = -2; var5 <= 2; ++var5) {
            for(int var6 = -2; var6 <= 2; ++var6) {
               if (var1.isAirBlock(var3.add(var5, -1, var6)) && var1.isAirBlock(var3.add(var5, -2, var6))) {
                  return false;
               }
            }
         }

         for(int var8 = -1; var8 <= 0; ++var8) {
            for(int var13 = -2; var13 <= 2; ++var13) {
               for(int var7 = -2; var7 <= 2; ++var7) {
                  var1.setBlockState(var3.add(var13, var8, var7), this.K, 2);
               }
            }
         }

         var1.setBlockState(var3, this.w, 2);

         for(EnumFacing var14 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            var1.setBlockState(var3.offset(var14), this.w, 2);
         }

         for(int var10 = -2; var10 <= 2; ++var10) {
            for(int var15 = -2; var15 <= 2; ++var15) {
               if (var10 == -2 || var10 == 2 || var15 == -2 || var15 == 2) {
                  var1.setBlockState(var3.add(var10, 1, var15), this.K, 2);
               }
            }
         }

         var1.setBlockState(var3.add(2, 1, 0), this.l, 2);
         var1.setBlockState(var3.add(-2, 1, 0), this.l, 2);
         var1.setBlockState(var3.add(0, 1, 2), this.l, 2);
         var1.setBlockState(var3.add(0, 1, -2), this.l, 2);

         for(int var11 = -1; var11 <= 1; ++var11) {
            for(int var16 = -1; var16 <= 1; ++var16) {
               if (var11 == 0 && var16 == 0) {
                  var1.setBlockState(var3.add(var11, 4, var16), this.K, 2);
               } else {
                  var1.setBlockState(var3.add(var11, 4, var16), this.l, 2);
               }
            }
         }

         for(int var12 = 1; var12 <= 3; ++var12) {
            var1.setBlockState(var3.add(-1, var12, -1), this.K, 2);
            var1.setBlockState(var3.add(-1, var12, 1), this.K, 2);
            var1.setBlockState(var3.add(1, var12, -1), this.K, 2);
            var1.setBlockState(var3.add(1, var12, 1), this.K, 2);
         }

         return true;
      }
   }

   static {
      g = BlockStateHelper.forBlock(Blocks.sand).where(BlockSand.VARIANT, Predicates.equalTo(BlockSand$EnumType.SAND));
   }
}
