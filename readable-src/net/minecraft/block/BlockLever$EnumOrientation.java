package net.minecraft.block;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;

public enum BlockLever$EnumOrientation implements IStringSerializable {
   DOWN_X(0, "down_x", EnumFacing.DOWN),
   EAST(1, "east", EnumFacing.EAST),
   WEST(2, "west", EnumFacing.WEST),
   SOUTH(3, "south", EnumFacing.SOUTH),
   NORTH(4, "north", EnumFacing.NORTH),
   UP_Z(5, "up_z", EnumFacing.UP),
   UP_X(6, "up_x", EnumFacing.UP),
   DOWN_Z(7, "down_z", EnumFacing.DOWN);

   public static final BlockLever$EnumOrientation[] META_LOOKUP = new BlockLever$EnumOrientation[values().length];
   public final int meta;
   public final String name;
   public final EnumFacing facing;
   public static final BlockLever$EnumOrientation[] N = u();

   BlockLever$EnumOrientation(int arg2, String arg3, EnumFacing arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.facing = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockLever$EnumOrientation byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   public static BlockLever$EnumOrientation forFacings(EnumFacing var0, EnumFacing var1) {
      switch (BlockLever$1.$SwitchMap$net$minecraft$util$EnumFacing[var0.ordinal()]) {
         case 1:
            switch (BlockLever$1.$SwitchMap$net$minecraft$util$EnumFacing$Axis[var1.getAxis().ordinal()]) {
               case 1:
                  return DOWN_X;
               case 2:
                  return DOWN_Z;
               default:
                  throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
            }
         case 2:
            switch (BlockLever$1.$SwitchMap$net$minecraft$util$EnumFacing$Axis[var1.getAxis().ordinal()]) {
               case 1:
                  return UP_X;
               case 2:
                  return UP_Z;
               default:
                  throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
            }
         case 3:
            return NORTH;
         case 4:
            return SOUTH;
         case 5:
            return WEST;
         case 6:
            return EAST;
         default:
            throw new IllegalArgumentException("Invalid facing: " + var0);
      }
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockLever$EnumOrientation[] u() {
      return new BlockLever$EnumOrientation[]{DOWN_X, EAST, WEST, SOUTH, NORTH, UP_Z, UP_X, DOWN_Z};
   }

   static {
      for (BlockLever$EnumOrientation var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
