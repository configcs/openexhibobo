package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockStaticLiquid extends BlockLiquid {
   public static final String b = "doFireTick";

   public BlockStaticLiquid(Material var1) {
      super(var1);
      this.setTickRandomly(false);
      if (var1 == Material.lava) {
         this.setTickRandomly(true);
      }

   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!this.checkForMixing(var1, var2, var3)) {
         this.updateLiquid(var1, var2, var3);
      }

   }

   public void updateLiquid(World var1, BlockPos var2, IBlockState var3) {
      BlockDynamicLiquid var4 = getFlowingBlock(this.blockMaterial);
      var1.setBlockState(var2, var4.getDefaultState().withProperty(LEVEL, (Integer)var3.getValue(LEVEL)), 2);
      var1.scheduleUpdate(var2, var4, this.tickRate(var1));
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this.blockMaterial == Material.lava && var1.getGameRules().getBoolean("doFireTick")) {
         int var6 = var4.nextInt(3);
         if (var6 > 0) {
            BlockPos var7 = var2;

            for(int var8 = 0; var8 < var6; ++var8) {
               var7 = var7.add(var4.nextInt(3) - 1, 1, var4.nextInt(3) - 1);
               Block var9 = var1.getBlockState(var7).getBlock();
               if (var9.blockMaterial == Material.air) {
                  if (this.isSurroundingBlockFlammable(var1, var7)) {
                     var1.setBlockState(var7, Blocks.fire.getDefaultState());
                     return;
                  }
               } else if (var9.blockMaterial.blocksMovement()) {
                  return;
               }
            }
         } else {
            for(int var10 = 0; var10 < 3; ++var10) {
               BlockPos var11 = var2.add(var4.nextInt(3) - 1, 0, var4.nextInt(3) - 1);
               if (var1.isAirBlock(var11.up()) && this.getCanBlockBurn(var1, var11)) {
                  var1.setBlockState(var11.up(), Blocks.fire.getDefaultState());
               }
            }
         }
      }

   }

   public boolean isSurroundingBlockFlammable(World var1, BlockPos var2) {
      for(EnumFacing var7 : EnumFacing.values()) {
         if (this.getCanBlockBurn(var1, var2.offset(var7))) {
            return true;
         }
      }

      return false;
   }

   public boolean getCanBlockBurn(World var1, BlockPos var2) {
      return var1.getBlockState(var2).getBlock().getMaterial().B();
   }
}
