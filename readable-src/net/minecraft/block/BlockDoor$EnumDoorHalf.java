package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockDoor$EnumDoorHalf implements IStringSerializable {
   UPPER,
   LOWER;

   public static final BlockDoor$EnumDoorHalf[] $VALUES = y();

   @Override
   public String toString() {
      return this.getName();
   }

   @Override
   public String getName() {
      return this == UPPER ? "upper" : "lower";
   }

   public static BlockDoor$EnumDoorHalf[] y() {
      return new BlockDoor$EnumDoorHalf[]{UPPER, LOWER};
   }
}
