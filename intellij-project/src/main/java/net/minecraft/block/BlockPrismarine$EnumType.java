package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockPrismarine$EnumType implements IStringSerializable {
   ROUGH(0, "prismarine", "rough"),
   BRICKS(1, "prismarine_bricks", "bricks"),
   DARK(2, "dark_prismarine", "dark");

   public static final BlockPrismarine$EnumType[] META_LOOKUP = new BlockPrismarine$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String e;
   public static final BlockPrismarine$EnumType[] o = s();

   BlockPrismarine$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.e = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockPrismarine$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String m() {
      return this.e;
   }

   public static BlockPrismarine$EnumType[] s() {
      return new BlockPrismarine$EnumType[]{ROUGH, BRICKS, DARK};
   }

   static {
      for (BlockPrismarine$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
