package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockTrapDoor$DoorHalf implements IStringSerializable {
   TOP("top"),
   BOTTOM("bottom");

   public final String name;
   public static final BlockTrapDoor$DoorHalf[] $VALUES = I();

   BlockTrapDoor$DoorHalf(String arg2) {
      this.name = arg2;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockTrapDoor$DoorHalf[] I() {
      return new BlockTrapDoor$DoorHalf[]{TOP, BOTTOM};
   }
}
