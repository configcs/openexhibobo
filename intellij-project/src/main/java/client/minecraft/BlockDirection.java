package client.minecraft;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public enum BlockDirection {
   DOWN(EnumFacing.DOWN),
   INSTANCE(EnumFacing.UP),
   NORTH(EnumFacing.NORTH),
   SOUTH(EnumFacing.SOUTH),
   WEST(EnumFacing.WEST),
   EAST(EnumFacing.EAST),
   NORTH_WEST(EnumFacing.NORTH, EnumFacing.WEST),
   NORTH_EAST(EnumFacing.NORTH, EnumFacing.EAST),
   SOUTH_WEST(EnumFacing.SOUTH, EnumFacing.WEST),
   SOUTH_EAST(EnumFacing.SOUTH, EnumFacing.EAST),
   DOWN_NORTH(EnumFacing.DOWN, EnumFacing.NORTH),
   DOWN_SOUTH(EnumFacing.DOWN, EnumFacing.SOUTH),
   UP_NORTH(EnumFacing.UP, EnumFacing.NORTH),
   UP_SOUTH(EnumFacing.UP, EnumFacing.SOUTH),
   DOWN_WEST(EnumFacing.DOWN, EnumFacing.WEST),
   DOWN_EAST(EnumFacing.DOWN, EnumFacing.EAST),
   UP_WEST(EnumFacing.UP, EnumFacing.WEST),
   UP_EAST(EnumFacing.UP, EnumFacing.EAST);

   public final EnumFacing facing;
   public EnumFacing facing_2;

   BlockDirection(EnumFacing arg2) {
      this.facing = arg2;
   }

   BlockDirection(EnumFacing arg2, EnumFacing arg3) {
      this.facing = arg2;
      this.facing_2 = arg3;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   public EnumFacing getFacing_2() {
      return this.facing_2;
   }

   BlockPos getBlockPosForBlockPos(BlockPos var1) {
      var1 = var1.offset(this.facing, 1);
      if (this.facing_2 != null) {
         var1 = var1.offset(this.facing_2, 1);
      }

      return var1;
   }

   public int getXOffset() {
      int var1 = this.facing.G();
      if (this.facing_2 != null) {
         var1 += this.facing_2.G();
      }

      return var1;
   }

   public int getYOffset() {
      int var1 = this.facing.W();
      if (this.facing_2 != null) {
         var1 += this.facing_2.W();
      }

      return var1;
   }

   public int getZOffset() {
      int var1 = this.facing.m();
      if (this.facing_2 != null) {
         var1 += this.facing_2.m();
      }

      return var1;
   }

   public boolean isDiagonal() {
      return this.facing_2 != null;
   }
}
