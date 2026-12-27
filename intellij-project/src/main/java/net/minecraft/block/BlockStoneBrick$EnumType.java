package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockStoneBrick$EnumType implements IStringSerializable {
   DEFAULT(0, "stonebrick", "default"),
   MOSSY(1, "mossy_stonebrick", "mossy"),
   CRACKED(2, "cracked_stonebrick", "cracked"),
   CHISELED(3, "chiseled_stonebrick", "chiseled");

   public static final BlockStoneBrick$EnumType[] META_LOOKUP = new BlockStoneBrick$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String w;
   public static final BlockStoneBrick$EnumType[] W = c();

   BlockStoneBrick$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.w = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockStoneBrick$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String R() {
      return this.w;
   }

   public static BlockStoneBrick$EnumType[] c() {
      return new BlockStoneBrick$EnumType[]{DEFAULT, MOSSY, CRACKED, CHISELED};
   }

   static {
      for (BlockStoneBrick$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
