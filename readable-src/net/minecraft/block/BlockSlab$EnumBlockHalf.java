package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockSlab$EnumBlockHalf implements IStringSerializable {
   TOP("top"),
   BOTTOM("bottom");

   public final String name;
   public static final BlockSlab$EnumBlockHalf[] $VALUES = m();

   BlockSlab$EnumBlockHalf(String arg2) {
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

   public static BlockSlab$EnumBlockHalf[] m() {
      return new BlockSlab$EnumBlockHalf[]{TOP, BOTTOM};
   }
}
