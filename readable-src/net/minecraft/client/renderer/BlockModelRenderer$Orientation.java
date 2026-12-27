package net.minecraft.client.renderer;

import net.minecraft.util.EnumFacing;

public enum BlockModelRenderer$Orientation {
   DOWN(EnumFacing.DOWN, false),
   UP(EnumFacing.UP, false),
   NORTH(EnumFacing.NORTH, false),
   SOUTH(EnumFacing.SOUTH, false),
   WEST(EnumFacing.WEST, false),
   EAST(EnumFacing.EAST, false),
   FLIP_DOWN(EnumFacing.DOWN, true),
   FLIP_UP(EnumFacing.UP, true),
   FLIP_NORTH(EnumFacing.NORTH, true),
   FLIP_SOUTH(EnumFacing.SOUTH, true),
   FLIP_WEST(EnumFacing.WEST, true),
   FLIP_EAST(EnumFacing.EAST, true);

   public final int q;
   public static final BlockModelRenderer$Orientation[] $VALUES = n();

   BlockModelRenderer$Orientation(EnumFacing arg2, boolean arg3) {
      this.q = arg2.getIndex() + (arg3 ? EnumFacing.values().length : 0);
   }

   public static BlockModelRenderer$Orientation[] n() {
      return new BlockModelRenderer$Orientation[]{DOWN, UP, NORTH, SOUTH, WEST, EAST, FLIP_DOWN, FLIP_UP, FLIP_NORTH, FLIP_SOUTH, FLIP_WEST, FLIP_EAST};
   }
}
