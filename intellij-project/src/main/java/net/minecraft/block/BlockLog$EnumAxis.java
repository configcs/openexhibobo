package net.minecraft.block;

import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.IStringSerializable;

public enum BlockLog$EnumAxis implements IStringSerializable {
   X("x"),
   Y("y"),
   Z("z"),
   NONE("none");

   public final String name;
   public static final BlockLog$EnumAxis[] $VALUES = H();

   BlockLog$EnumAxis(String arg2) {
      this.name = arg2;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockLog$EnumAxis fromFacingAxis(EnumFacing$Axis var0) {
      switch (BlockLog$1.$SwitchMap$net$minecraft$util$EnumFacing$Axis[var0.ordinal()]) {
         case 1:
            return X;
         case 2:
            return Y;
         case 3:
            return Z;
         default:
            return NONE;
      }
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockLog$EnumAxis[] H() {
      return new BlockLog$EnumAxis[]{X, Y, Z, NONE};
   }
}
