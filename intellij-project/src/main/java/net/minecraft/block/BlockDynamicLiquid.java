package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public class BlockDynamicLiquid extends BlockLiquid {
   int adjacentSourceBlocks;

   public BlockDynamicLiquid(Material var1) {
      super(var1);
   }

   public void placeStaticBlock(World var1, BlockPos var2, IBlockState var3) {
      var1.setBlockState(var2, getStaticBlock(this.blockMaterial).getDefaultState().withProperty(LEVEL, (Integer)var3.getValue(LEVEL)), 2);
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      int var6 = (Integer)var3.getValue(LEVEL);
      byte var7 = 1;
      if (this.blockMaterial == Material.lava && !var1.provider.p()) {
         var7 = 2;
      }

      int var8 = this.tickRate(var1);
      if (var6 > 0) {
         int var9 = -100;
         this.adjacentSourceBlocks = 0;

         for(EnumFacing var11 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            var9 = this.checkAdjacentBlock(var1, var2.offset(var11), var9);
         }

         int var16 = var9 + var7;
         if (var16 >= 8 || var9 < 0) {
            var16 = -1;
         }

         if (this.getLevel(var1, var2.up()) >= 0) {
            int var18 = this.getLevel(var1, var2.up());
            if (var18 >= 8) {
               var16 = var18;
            } else {
               var16 = var18 + 8;
            }
         }

         if (this.adjacentSourceBlocks >= 2 && this.blockMaterial == Material.water) {
            IBlockState var19 = var1.getBlockState(var2.down());
            if (var19.getBlock().getMaterial().isSolid()) {
               var16 = 0;
            } else if (var19.getBlock().getMaterial() == this.blockMaterial && (Integer)var19.getValue(LEVEL) == 0) {
               var16 = 0;
            }
         }

         if (this.blockMaterial == Material.lava && var6 < 8 && var16 < 8 && var16 > var6 && var4.nextInt(4) != 0) {
            var8 *= 4;
         }

         if (var16 == var6) {
            this.placeStaticBlock(var1, var2, var3);
         } else {
            var6 = var16;
            if (var16 < 0) {
               var1.setBlockToAir(var2);
            } else {
               var3 = var3.withProperty(LEVEL, var16);
               var1.setBlockState(var2, var3, 2);
               var1.scheduleUpdate(var2, this, var8);
               var1.notifyNeighborsOfStateChange(var2, this);
            }
         }
      } else {
         this.placeStaticBlock(var1, var2, var3);
      }

      IBlockState var15 = var1.getBlockState(var2.down());
      if (this.canFlowInto(var1, var2.down(), var15)) {
         if (this.blockMaterial == Material.lava && var1.getBlockState(var2.down()).getBlock().getMaterial() == Material.water) {
            var1.setBlockState(var2.down(), Blocks.stone.getDefaultState());
            this.triggerMixEffects(var1, var2.down());
            return;
         }

         if (var6 >= 8) {
            this.tryFlowInto(var1, var2.down(), var15, var6);
         } else {
            this.tryFlowInto(var1, var2.down(), var15, var6 + 8);
         }
      } else if (var6 >= 0 && (var6 == 0 || this.isBlocked(var1, var2.down(), var15))) {
         Set var17 = this.getPossibleFlowDirections(var1, var2);
         int var20 = var6 + var7;
         if (var6 >= 8) {
            var20 = 1;
         }

         if (var20 >= 8) {
            return;
         }

         for(EnumFacing var13 : client.util.DecompilerRuntime.<EnumFacing>asIterable(var17)) {
            this.tryFlowInto(var1, var2.offset(var13), var1.getBlockState(var2.offset(var13)), var20);
         }
      }

   }

   public void tryFlowInto(World var1, BlockPos var2, IBlockState var3, int var4) {
      if (this.canFlowInto(var1, var2, var3)) {
         if (var3.getBlock() != Blocks.air) {
            if (this.blockMaterial == Material.lava) {
               this.triggerMixEffects(var1, var2);
            } else {
               var3.getBlock().dropBlockAsItem(var1, var2, var3, 0);
            }
         }

         var1.setBlockState(var2, this.getDefaultState().withProperty(LEVEL, var4), 3);
      }

   }

   public int j(World var1, BlockPos var2, int var3, EnumFacing var4) {
      int var6 = 1000;

      for(EnumFacing var8 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (var8 != var4) {
            BlockPos var9 = var2.offset(var8);
            IBlockState var10 = var1.getBlockState(var9);
            if (!this.isBlocked(var1, var9, var10) && (var10.getBlock().getMaterial() != this.blockMaterial || (Integer)var10.getValue(LEVEL) > 0)) {
               if (!this.isBlocked(var1, var9.down(), var10)) {
                  return var3;
               }

               if (var3 < 4) {
                  int var11 = this.j(var1, var9, var3 + 1, var8.getOpposite());
                  if (var11 < var6) {
                     var6 = var11;
                  }
               }
            }
         }
      }

      return var6;
   }

   public Set getPossibleFlowDirections(World var1, BlockPos var2) {
      int var4 = 1000;
      EnumSet var5 = EnumSet.noneOf(EnumFacing.class);

      for(EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         BlockPos var8 = var2.offset(var7);
         IBlockState var9 = var1.getBlockState(var8);
         if (!this.isBlocked(var1, var8, var9) && (var9.getBlock().getMaterial() != this.blockMaterial || (Integer)var9.getValue(LEVEL) > 0)) {
            int var10;
            if (this.isBlocked(var1, var8.down(), var1.getBlockState(var8.down()))) {
               var10 = this.j(var1, var8, 1, var7.getOpposite());
            } else {
               var10 = 0;
            }

            if (var10 < var4) {
               var5.clear();
            }

            if (var10 <= var4) {
               var5.add(var7);
               var4 = var10;
            }
         }
      }

      return var5;
   }

   public boolean isBlocked(World var1, BlockPos var2, IBlockState var3) {
      Block var4 = var1.getBlockState(var2).getBlock();
      return !(var4 instanceof BlockDoor) && var4 != Blocks.standing_sign && var4 != Blocks.ladder && var4 != Blocks.reeds ? (var4.blockMaterial == Material.portal ? true : var4.blockMaterial.blocksMovement()) : true;
   }

   public int checkAdjacentBlock(World var1, BlockPos var2, int var3) {
      int var4 = this.getLevel(var1, var2);
      if (var4 < 0) {
         return var3;
      } else {
         if (var4 == 0) {
            ++this.adjacentSourceBlocks;
         }

         if (var4 >= 8) {
            var4 = 0;
         }

         return var3 >= 0 && var4 >= var3 ? var3 : var4;
      }
   }

   public boolean canFlowInto(World var1, BlockPos var2, IBlockState var3) {
      Material var4 = var3.getBlock().getMaterial();
      return var4 != this.blockMaterial && var4 != Material.lava && !this.isBlocked(var1, var2, var3);
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      if (!this.checkForMixing(var1, var2, var3)) {
         var1.scheduleUpdate(var2, this, this.tickRate(var1));
      }

   }
}
