package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockSand$EnumType implements IStringSerializable {
   SAND(0, "sand", "default", MapColor.sandColor),
   RED_SAND(1, "red_sand", "red", MapColor.adobeColor);

   public static final BlockSand$EnumType[] META_LOOKUP = new BlockSand$EnumType[values().length];
   public final int meta;
   public final String name;
   public final MapColor mapColor;
   public final String M;
   public static final BlockSand$EnumType[] b = o();

   BlockSand$EnumType(int arg2, String arg3, String arg4, MapColor arg5) {
      this.meta = arg2;
      this.name = arg3;
      this.mapColor = arg5;
      this.M = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public MapColor getMapColor() {
      return this.mapColor;
   }

   public static BlockSand$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String Q() {
      return this.M;
   }

   public static BlockSand$EnumType[] o() {
      return new BlockSand$EnumType[]{SAND, RED_SAND};
   }

   static {
      for (BlockSand$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
