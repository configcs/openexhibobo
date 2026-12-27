package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockStoneSlabNew$EnumType implements IStringSerializable {
   RED_SANDSTONE(0, "red_sandstone", BlockSand$EnumType.RED_SAND.getMapColor());

   public static final BlockStoneSlabNew$EnumType[] META_LOOKUP = new BlockStoneSlabNew$EnumType[values().length];
   public final int meta;
   public final String name;
   public final MapColor Y;
   public static final BlockStoneSlabNew$EnumType[] f = J();

   BlockStoneSlabNew$EnumType(int arg2, String arg3, MapColor arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.Y = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   public MapColor Q() {
      return this.Y;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockStoneSlabNew$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String L() {
      return this.name;
   }

   public static BlockStoneSlabNew$EnumType[] J() {
      return new BlockStoneSlabNew$EnumType[]{RED_SANDSTONE};
   }

   static {
      for (BlockStoneSlabNew$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
