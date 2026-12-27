package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockDoor$EnumHingePosition implements IStringSerializable {
   LEFT,
   RIGHT;

   public static final BlockDoor$EnumHingePosition[] $VALUES = v();

   @Override
   public String toString() {
      return this.getName();
   }

   @Override
   public String getName() {
      return this == LEFT ? "left" : "right";
   }

   public static BlockDoor$EnumHingePosition[] v() {
      return new BlockDoor$EnumHingePosition[]{LEFT, RIGHT};
   }
}
