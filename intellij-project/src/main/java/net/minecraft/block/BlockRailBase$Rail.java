package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public class BlockRailBase$Rail {
   public final World world;
   public final BlockPos pos;
   public final BlockRailBase k;
   public IBlockState state;
   public final boolean n;
   public final List y;
   final BlockRailBase this$0;

   public BlockRailBase$Rail(final BlockRailBase var1, World var2, BlockPos var3, IBlockState var4) {
      this.this$0 = var1;
      this.y = Lists.newArrayList();
      this.world = var2;
      this.pos = var3;
      this.state = var4;
      this.k = (BlockRailBase)var4.getBlock();
      BlockRailBase$EnumRailDirection var5 = (BlockRailBase$EnumRailDirection)var4.getValue(var1.getShapeProperty());
      this.n = this.k.isPowered;
      this.s(var5);
   }

   public void s(BlockRailBase$EnumRailDirection var1) {
      this.y.clear();
      switch (var1.ordinal()) {
         case 0:
            this.y.add(this.pos.north());
            this.y.add(this.pos.south());
            break;
         case 1:
            this.y.add(this.pos.west());
            this.y.add(this.pos.east());
            break;
         case 2:
            this.y.add(this.pos.west());
            this.y.add(this.pos.east().up());
            break;
         case 3:
            this.y.add(this.pos.west().up());
            this.y.add(this.pos.east());
            break;
         case 4:
            this.y.add(this.pos.north().up());
            this.y.add(this.pos.south());
            break;
         case 5:
            this.y.add(this.pos.north());
            this.y.add(this.pos.south().up());
            break;
         case 6:
            this.y.add(this.pos.east());
            this.y.add(this.pos.south());
            break;
         case 7:
            this.y.add(this.pos.west());
            this.y.add(this.pos.south());
            break;
         case 8:
            this.y.add(this.pos.west());
            this.y.add(this.pos.north());
            break;
         case 9:
            this.y.add(this.pos.east());
            this.y.add(this.pos.north());
      }

   }

   public void O() {
      for(int var2 = 0; var2 < this.y.size(); ++var2) {
         BlockRailBase$Rail var3 = this.findRailAt((BlockPos)this.y.get(var2));
         if (var3 != null && var3.A(this)) {
            this.y.set(var2, var3.pos);
         } else {
            this.y.remove(var2--);
         }
      }

   }

   public boolean hasRailAt(BlockPos var1) {
      return BlockRailBase.isRailBlock(this.world, var1) || BlockRailBase.isRailBlock(this.world, var1.up()) || BlockRailBase.isRailBlock(this.world, var1.down());
   }

   public BlockRailBase$Rail findRailAt(BlockPos var1) {
      IBlockState var2 = this.world.getBlockState(var1);
      if (BlockRailBase.p(var2)) {
         BlockRailBase var8 = this.this$0;
         Objects.requireNonNull(var8);
         return new BlockRailBase$Rail(var8, this.world, var1, var2);
      } else {
         BlockPos var3 = var1.up();
         var2 = this.world.getBlockState(var3);
         if (BlockRailBase.p(var2)) {
            BlockRailBase var7 = this.this$0;
            Objects.requireNonNull(var7);
            return new BlockRailBase$Rail(var7, this.world, var3, var2);
         } else {
            var3 = var1.down();
            var2 = this.world.getBlockState(var3);
            BlockRailBase$Rail var10000;
            if (BlockRailBase.p(var2)) {
               BlockRailBase var10002 = this.this$0;
               Objects.requireNonNull(var10002);
               var10000 = new BlockRailBase$Rail(var10002, this.world, var3, var2);
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }
   }

   public boolean A(BlockRailBase$Rail var1) {
      return this.v(var1.pos);
   }

   public boolean v(BlockPos var1) {
      for(int var3 = 0; var3 < this.y.size(); ++var3) {
         BlockPos var4 = (BlockPos)this.y.get(var3);
         if (var4.getX() == var1.getX() && var4.getZ() == var1.getZ()) {
            return true;
         }
      }

      return false;
   }

   public int countAdjacentRails() {
      int var2 = 0;

      for(EnumFacing var4 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (this.hasRailAt(this.pos.offset(var4))) {
            ++var2;
         }
      }

      return var2;
   }

   public boolean O(BlockRailBase$Rail var1) {
      return this.A(var1) || this.y.size() != 2;
   }

   public void S(BlockRailBase$Rail var1) {
      this.y.add(var1.pos);
      BlockPos var2 = this.pos.north();
      BlockPos var3 = this.pos.south();
      BlockPos var4 = this.pos.west();
      BlockPos var5 = this.pos.east();
      boolean var6 = this.v(var2);
      boolean var7 = this.v(var3);
      boolean var8 = this.v(var4);
      boolean var9 = this.v(var5);
      BlockRailBase$EnumRailDirection var10 = null;
      if (var6 || var7) {
         var10 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      }

      if (var8 || var9) {
         var10 = BlockRailBase$EnumRailDirection.EAST_WEST;
      }

      if (!this.n) {
         if (var7 && var9 && !var6 && !var8) {
            var10 = BlockRailBase$EnumRailDirection.SOUTH_EAST;
         }

         if (var7 && var8 && !var6 && !var9) {
            var10 = BlockRailBase$EnumRailDirection.SOUTH_WEST;
         }

         if (var6 && var8 && !var7 && !var9) {
            var10 = BlockRailBase$EnumRailDirection.NORTH_WEST;
         }

         if (var6 && var9 && !var7 && !var8) {
            var10 = BlockRailBase$EnumRailDirection.NORTH_EAST;
         }
      }

      if (var10 == BlockRailBase$EnumRailDirection.NORTH_SOUTH) {
         if (BlockRailBase.isRailBlock(this.world, var2.up())) {
            var10 = BlockRailBase$EnumRailDirection.ASCENDING_NORTH;
         }

         if (BlockRailBase.isRailBlock(this.world, var3.up())) {
            var10 = BlockRailBase$EnumRailDirection.ASCENDING_SOUTH;
         }
      }

      if (var10 == BlockRailBase$EnumRailDirection.EAST_WEST) {
         if (BlockRailBase.isRailBlock(this.world, var5.up())) {
            var10 = BlockRailBase$EnumRailDirection.ASCENDING_EAST;
         }

         if (BlockRailBase.isRailBlock(this.world, var4.up())) {
            var10 = BlockRailBase$EnumRailDirection.ASCENDING_WEST;
         }
      }

      if (var10 == null) {
         var10 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      }

      this.state = this.state.withProperty(this.k.getShapeProperty(), var10);
      this.world.setBlockState(this.pos, this.state, 3);
   }

   public boolean u(BlockPos var1) {
      BlockRailBase$Rail var2 = this.findRailAt(var1);
      if (var2 == null) {
         return false;
      } else {
         var2.O();
         return var2.O(this);
      }
   }

   public BlockRailBase$Rail L(boolean var1, boolean var2) {
      BlockPos var4 = this.pos.north();
      BlockPos var5 = this.pos.south();
      BlockPos var6 = this.pos.west();
      BlockPos var7 = this.pos.east();
      boolean var8 = this.u(var4);
      boolean var9 = this.u(var5);
      boolean var10 = this.u(var6);
      boolean var11 = this.u(var7);
      BlockRailBase$EnumRailDirection var12 = null;
      if ((var8 || var9) && !var10 && !var11) {
         var12 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      }

      if ((var10 || var11) && !var8 && !var9) {
         var12 = BlockRailBase$EnumRailDirection.EAST_WEST;
      }

      if (!this.n) {
         if (var9 && var11 && !var8 && !var10) {
            var12 = BlockRailBase$EnumRailDirection.SOUTH_EAST;
         }

         if (var9 && var10 && !var8 && !var11) {
            var12 = BlockRailBase$EnumRailDirection.SOUTH_WEST;
         }

         if (var8 && var10 && !var9 && !var11) {
            var12 = BlockRailBase$EnumRailDirection.NORTH_WEST;
         }

         if (var8 && var11 && !var9 && !var10) {
            var12 = BlockRailBase$EnumRailDirection.NORTH_EAST;
         }
      }

      if (var12 == null) {
         if (var8 || var9) {
            var12 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
         }

         if (var10 || var11) {
            var12 = BlockRailBase$EnumRailDirection.EAST_WEST;
         }

         if (!this.n) {
            if (var1) {
               if (var9 && var11) {
                  var12 = BlockRailBase$EnumRailDirection.SOUTH_EAST;
               }

               if (var10 && var9) {
                  var12 = BlockRailBase$EnumRailDirection.SOUTH_WEST;
               }

               if (var11 && var8) {
                  var12 = BlockRailBase$EnumRailDirection.NORTH_EAST;
               }

               if (var8 && var10) {
                  var12 = BlockRailBase$EnumRailDirection.NORTH_WEST;
               }
            } else {
               if (var8 && var10) {
                  var12 = BlockRailBase$EnumRailDirection.NORTH_WEST;
               }

               if (var11 && var8) {
                  var12 = BlockRailBase$EnumRailDirection.NORTH_EAST;
               }

               if (var10 && var9) {
                  var12 = BlockRailBase$EnumRailDirection.SOUTH_WEST;
               }

               if (var9 && var11) {
                  var12 = BlockRailBase$EnumRailDirection.SOUTH_EAST;
               }
            }
         }
      }

      if (var12 == BlockRailBase$EnumRailDirection.NORTH_SOUTH) {
         if (BlockRailBase.isRailBlock(this.world, var4.up())) {
            var12 = BlockRailBase$EnumRailDirection.ASCENDING_NORTH;
         }

         if (BlockRailBase.isRailBlock(this.world, var5.up())) {
            var12 = BlockRailBase$EnumRailDirection.ASCENDING_SOUTH;
         }
      }

      if (var12 == BlockRailBase$EnumRailDirection.EAST_WEST) {
         if (BlockRailBase.isRailBlock(this.world, var7.up())) {
            var12 = BlockRailBase$EnumRailDirection.ASCENDING_EAST;
         }

         if (BlockRailBase.isRailBlock(this.world, var6.up())) {
            var12 = BlockRailBase$EnumRailDirection.ASCENDING_WEST;
         }
      }

      if (var12 == null) {
         var12 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      }

      this.s(var12);
      this.state = this.state.withProperty(this.k.getShapeProperty(), var12);
      if (var2 || this.world.getBlockState(this.pos) != this.state) {
         this.world.setBlockState(this.pos, this.state, 3);

         for(int var13 = 0; var13 < this.y.size(); ++var13) {
            BlockRailBase$Rail var14 = this.findRailAt((BlockPos)this.y.get(var13));
            if (var14 != null) {
               var14.O();
               if (var14.O(this)) {
                  var14.S(this);
               }
            }
         }
      }

      return this;
   }

   public IBlockState getBlockState() {
      return this.state;
   }
}
