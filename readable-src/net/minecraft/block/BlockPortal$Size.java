package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.world.World;

public class BlockPortal$Size {
   public final World world;
   public final EnumFacing$Axis axis;
   public final EnumFacing y;
   public final EnumFacing W;
   public int K = 0;
   public BlockPos L;
   public int C;
   public int J;

   public BlockPortal$Size(World var1, BlockPos var2, EnumFacing$Axis var3) {
      this.world = var1;
      this.axis = var3;
      if (var3 == EnumFacing$Axis.X) {
         this.W = EnumFacing.EAST;
         this.y = EnumFacing.WEST;
      } else {
         this.W = EnumFacing.NORTH;
         this.y = EnumFacing.SOUTH;
      }

      BlockPos var5 = var2;

      while (var2.getY() > var5.getY() - 21 && var2.getY() > 0 && this.n(var1.getBlockState(var2.down()).getBlock())) {
         var2 = var2.down();
      }

      int var6 = this.A(var2, this.W) - 1;
      if (var6 >= 0) {
         this.L = var2.offset(this.W, var6);
         this.J = this.A(this.L, this.y);
         if (this.J < 2 || this.J > 21) {
            this.L = null;
            this.J = 0;
         }
      }

      if (this.L != null) {
         this.C = this.Z();
      }
   }

   public int A(BlockPos var1, EnumFacing var2) {
      int var4;
      for (var4 = 0; var4 < 22; var4++) {
         BlockPos var5 = var1.offset(var2, var4);
         if (!this.n(this.world.getBlockState(var5).getBlock()) || this.world.getBlockState(var5.down()).getBlock() != Blocks.obsidian) {
            break;
         }
      }

      Block var6 = this.world.getBlockState(var1.offset(var2, var4)).getBlock();
      return var6 == Blocks.obsidian ? var4 : 0;
   }

   public int z() {
      return this.C;
   }

   public int T() {
      return this.J;
   }

   public int Z() {
      label56:
      for (this.C = 0; this.C < 21; this.C++) {
         for (int var2 = 0; var2 < this.J; var2++) {
            BlockPos var3 = this.L.offset(this.y, var2).up(this.C);
            Block var4 = this.world.getBlockState(var3).getBlock();
            if (!this.n(var4)) {
               break label56;
            }

            if (var4 == Blocks.portal) {
               this.K++;
            }

            if (var2 == 0) {
               var4 = this.world.getBlockState(var3.offset(this.W)).getBlock();
               if (var4 != Blocks.obsidian) {
                  break label56;
               }
            } else if (var2 == this.J - 1) {
               var4 = this.world.getBlockState(var3.offset(this.y)).getBlock();
               if (var4 != Blocks.obsidian) {
                  break label56;
               }
            }
         }
      }

      for (int var5 = 0; var5 < this.J; var5++) {
         if (this.world.getBlockState(this.L.offset(this.y, var5).up(this.C)).getBlock() != Blocks.obsidian) {
            this.C = 0;
            break;
         }
      }

      if (this.C <= 21 && this.C >= 3) {
         return this.C;
      }

      this.L = null;
      this.J = 0;
      this.C = 0;
      return 0;
   }

   public boolean n(Block var1) {
      return var1.blockMaterial == Material.air || var1 == Blocks.fire || var1 == Blocks.portal;
   }

   public boolean M() {
      return this.L != null && this.J >= 2 && this.J <= 21 && this.C >= 3 && this.C <= 21;
   }

   public void w() {
      for (int var2 = 0; var2 < this.J; var2++) {
         BlockPos var3 = this.L.offset(this.y, var2);

         for (int var4 = 0; var4 < this.C; var4++) {
            this.world.setBlockState(var3.up(var4), Blocks.portal.getDefaultState().withProperty(BlockPortal.AXIS, this.axis), 2);
         }
      }
   }
}
