package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockWall$EnumType implements IStringSerializable {
   NORMAL(0, "cobblestone", "normal"),
   MOSSY(1, "mossy_cobblestone", "mossy");

   public static final BlockWall$EnumType[] META_LOOKUP = new BlockWall$EnumType[values().length];
   public final int meta;
   public final String name;
   public String j;
   public static final BlockWall$EnumType[] v = A();

   BlockWall$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.j = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockWall$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String C() {
      return this.j;
   }

   public static BlockWall$EnumType[] A() {
      return new BlockWall$EnumType[]{NORMAL, MOSSY};
   }

   static {
      for (BlockWall$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
