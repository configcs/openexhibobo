package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockQuartz$EnumType implements IStringSerializable {
   DEFAULT(0, "default", "default"),
   CHISELED(1, "chiseled", "chiseled"),
   LINES_Y(2, "lines_y", "lines"),
   LINES_X(3, "lines_x", "lines"),
   LINES_Z(4, "lines_z", "lines");

   public static final BlockQuartz$EnumType[] META_LOOKUP = new BlockQuartz$EnumType[values().length];
   public final int meta;
   public final String v;
   public final String t;
   public static final BlockQuartz$EnumType[] J = a();

   BlockQuartz$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.v = arg3;
      this.t = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.t;
   }

   public static BlockQuartz$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.v;
   }

   public static BlockQuartz$EnumType[] a() {
      return new BlockQuartz$EnumType[]{DEFAULT, CHISELED, LINES_Y, LINES_X, LINES_Z};
   }

   static {
      for (BlockQuartz$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
