package net.minecraft.block;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockRail extends BlockRailBase {
   public static final PropertyEnum SHAPE;

   public BlockRail() {
      super(false);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockRailBase$EnumRailDirection.NORTH_SOUTH));
   }

   public void onNeighborChangedInternal(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (var4.canProvidePower() && (new BlockRailBase$Rail(this, var1, var2, var3)).countAdjacentRails() == 3) {
         this.D(var1, var2, var3, false);
      }

   }

   public IProperty getShapeProperty() {
      return SHAPE;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(SHAPE, BlockRailBase$EnumRailDirection.byMetadata(var1));
   }

   public int getMetaFromState(IBlockState var1) {
      return ((BlockRailBase$EnumRailDirection)var1.getValue(SHAPE)).getMetadata();
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{SHAPE});
   }

   static {
      String var0 = "shape";
      SHAPE = PropertyEnum.create(var0, BlockRailBase$EnumRailDirection.class);
   }
}
