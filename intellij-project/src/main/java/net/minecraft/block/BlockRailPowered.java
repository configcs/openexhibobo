package net.minecraft.block;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockRailPowered extends BlockRailBase {
   public static final PropertyEnum SHAPE = PropertyEnum.create("shape", BlockRailBase$EnumRailDirection.class, new BlockRailPowered$1());
   public static final PropertyBool POWERED = PropertyBool.create("powered");

   public BlockRailPowered() {
      super(true);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockRailBase$EnumRailDirection.NORTH_SOUTH).withProperty(POWERED, false));
   }

   public boolean y(World var1, BlockPos var2, IBlockState var3, boolean var4, int var5) {
      if (var5 >= 8) {
         return false;
      }

      int var7 = var2.getX();
      int var8 = var2.getY();
      int var9 = var2.getZ();
      boolean var10 = true;
      BlockRailBase$EnumRailDirection var11 = (BlockRailBase$EnumRailDirection)var3.getValue(SHAPE);
      switch (BlockRailPowered$2.N[var11.ordinal()]) {
         case 1:
            if (var4) {
               var9++;
            } else {
               var9--;
            }
            break;
         case 2:
            if (var4) {
               var7--;
            } else {
               var7++;
            }
            break;
         case 3:
            if (var4) {
               var7--;
            } else {
               var7++;
               var8++;
               var10 = false;
            }

            var11 = BlockRailBase$EnumRailDirection.EAST_WEST;
            break;
         case 4:
            if (var4) {
               var7--;
               var8++;
               var10 = false;
            } else {
               var7++;
            }

            var11 = BlockRailBase$EnumRailDirection.EAST_WEST;
            break;
         case 5:
            if (var4) {
               var9++;
            } else {
               var9--;
               var8++;
               var10 = false;
            }

            var11 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
            break;
         case 6:
            if (var4) {
               var9++;
               var8++;
               var10 = false;
            } else {
               var9--;
            }

            var11 = BlockRailBase$EnumRailDirection.NORTH_SOUTH;
      }

      return this.C(var1, new BlockPos(var7, var8, var9), var4, var5, var11)
         ? true
         : var10 && this.C(var1, new BlockPos(var7, var8 - 1, var9), var4, var5, var11);
   }

   public boolean C(World var1, BlockPos var2, boolean var3, int var4, BlockRailBase$EnumRailDirection var5) {
      IBlockState var6 = var1.getBlockState(var2);
      if (var6.getBlock() != this) {
         return false;
      }

      BlockRailBase$EnumRailDirection var7 = (BlockRailBase$EnumRailDirection)var6.getValue(SHAPE);
      return var5 != BlockRailBase$EnumRailDirection.EAST_WEST
            || var7 != BlockRailBase$EnumRailDirection.NORTH_SOUTH
               && var7 != BlockRailBase$EnumRailDirection.ASCENDING_NORTH
               && var7 != BlockRailBase$EnumRailDirection.ASCENDING_SOUTH
         ? (
            var5 != BlockRailBase$EnumRailDirection.NORTH_SOUTH
                  || var7 != BlockRailBase$EnumRailDirection.EAST_WEST
                     && var7 != BlockRailBase$EnumRailDirection.ASCENDING_EAST
                     && var7 != BlockRailBase$EnumRailDirection.ASCENDING_WEST
               ? (((Boolean)var6.getValue(POWERED)) ? (var1.isBlockPowered(var2) ? true : this.y(var1, var2, var6, var3, var4 + 1)) : false)
               : false
         )
         : false;
   }

   @Override
   public void onNeighborChangedInternal(World var1, BlockPos var2, IBlockState var3, Block var4) {
      boolean var5 = (Boolean)var3.getValue(POWERED);
      boolean var6 = var1.isBlockPowered(var2) || this.y(var1, var2, var3, true, 0) || this.y(var1, var2, var3, false, 0);
      if (var6 != var5) {
         var1.setBlockState(var2, var3.withProperty(POWERED, var6), 3);
         var1.notifyNeighborsOfStateChange(var2.down(), this);
         if (((BlockRailBase$EnumRailDirection)var3.getValue(SHAPE)).isAscending()) {
            var1.notifyNeighborsOfStateChange(var2.up(), this);
         }
      }
   }

   @Override
   public IProperty getShapeProperty() {
      return SHAPE;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(SHAPE, BlockRailBase$EnumRailDirection.byMetadata(var1 & 7)).withProperty(POWERED, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((BlockRailBase$EnumRailDirection)var1.getValue(SHAPE)).getMetadata();
      if ((Boolean)var1.getValue(POWERED)) {
         var2 |= 8;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{SHAPE, POWERED});
   }
}
