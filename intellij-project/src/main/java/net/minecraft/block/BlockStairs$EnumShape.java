package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockStairs$EnumShape implements IStringSerializable {
   STRAIGHT("straight"),
   INNER_LEFT("inner_left"),
   INNER_RIGHT("inner_right"),
   OUTER_LEFT("outer_left"),
   OUTER_RIGHT("outer_right");

   public final String name;
   public static final BlockStairs$EnumShape[] $VALUES = P();

   BlockStairs$EnumShape(String arg2) {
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

   public static BlockStairs$EnumShape[] P() {
      return new BlockStairs$EnumShape[]{STRAIGHT, INNER_LEFT, INNER_RIGHT, OUTER_LEFT, OUTER_RIGHT};
   }
}
