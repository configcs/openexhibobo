package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockRedSandstone$EnumType implements IStringSerializable {
   DEFAULT(0, "red_sandstone", "default"),
   CHISELED(1, "chiseled_red_sandstone", "chiseled"),
   SMOOTH(2, "smooth_red_sandstone", "smooth");

   public static final BlockRedSandstone$EnumType[] META_LOOKUP = new BlockRedSandstone$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String S;
   public static final BlockRedSandstone$EnumType[] A = A();

   BlockRedSandstone$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.S = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockRedSandstone$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String u() {
      return this.S;
   }

   public static BlockRedSandstone$EnumType[] A() {
      return new BlockRedSandstone$EnumType[]{DEFAULT, CHISELED, SMOOTH};
   }

   static {
      for (BlockRedSandstone$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
