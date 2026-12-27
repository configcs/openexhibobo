package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockSandStone$EnumType implements IStringSerializable {
   DEFAULT(0, "sandstone", "default"),
   CHISELED(1, "chiseled_sandstone", "chiseled"),
   SMOOTH(2, "smooth_sandstone", "smooth");

   public static final BlockSandStone$EnumType[] META_LOOKUP = new BlockSandStone$EnumType[values().length];
   public final int metadata;
   public final String name;
   public final String N;
   public static final BlockSandStone$EnumType[] H = v();

   BlockSandStone$EnumType(int arg2, String arg3, String arg4) {
      this.metadata = arg2;
      this.name = arg3;
      this.N = arg4;
   }

   public int getMetadata() {
      return this.metadata;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockSandStone$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String T() {
      return this.N;
   }

   public static BlockSandStone$EnumType[] v() {
      return new BlockSandStone$EnumType[]{DEFAULT, CHISELED, SMOOTH};
   }

   static {
      for (BlockSandStone$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
