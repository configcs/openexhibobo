package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockTallGrass$EnumType implements IStringSerializable {
   DEAD_BUSH(0, "dead_bush"),
   GRASS(1, "tall_grass"),
   FERN(2, "fern");

   public static final BlockTallGrass$EnumType[] META_LOOKUP = new BlockTallGrass$EnumType[values().length];
   public final int meta;
   public final String name;
   public static final BlockTallGrass$EnumType[] s = A();

   BlockTallGrass$EnumType(int arg2, String arg3) {
      this.meta = arg2;
      this.name = arg3;
   }

   public int getMeta() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockTallGrass$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockTallGrass$EnumType[] A() {
      return new BlockTallGrass$EnumType[]{DEAD_BUSH, GRASS, FERN};
   }

   static {
      for (BlockTallGrass$EnumType var9 : values()) {
         META_LOOKUP[var9.getMeta()] = var9;
      }
   }
}
