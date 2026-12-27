package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockStairs$EnumHalf implements IStringSerializable {
   TOP("top"),
   BOTTOM("bottom");

   public final String name;
   public static final BlockStairs$EnumHalf[] $VALUES = k();

   BlockStairs$EnumHalf(String arg2) {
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

   public static BlockStairs$EnumHalf[] k() {
      return new BlockStairs$EnumHalf[]{TOP, BOTTOM};
   }
}
