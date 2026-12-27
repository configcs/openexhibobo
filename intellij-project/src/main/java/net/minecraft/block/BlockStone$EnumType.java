package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockStone$EnumType implements IStringSerializable {
   STONE(0, MapColor.stoneColor, "stone"),
   GRANITE(1, MapColor.dirtColor, "granite"),
   GRANITE_SMOOTH(2, MapColor.dirtColor, "smooth_granite", "graniteSmooth"),
   DIORITE(3, MapColor.quartzColor, "diorite"),
   DIORITE_SMOOTH(4, MapColor.quartzColor, "smooth_diorite", "dioriteSmooth"),
   ANDESITE(5, MapColor.stoneColor, "andesite"),
   ANDESITE_SMOOTH(6, MapColor.stoneColor, "smooth_andesite", "andesiteSmooth");

   public static final BlockStone$EnumType[] META_LOOKUP = new BlockStone$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String n;
   public final MapColor d;
   public static final BlockStone$EnumType[] v = E();

   BlockStone$EnumType(int arg2, MapColor arg3, String arg4) {
      this(arg2, arg3, arg4, arg4);
   }

   BlockStone$EnumType(int arg2, MapColor arg3, String arg4, String arg5) {
      this.meta = arg2;
      this.name = arg4;
      this.n = arg5;
      this.d = arg3;
   }

   public int getMetadata() {
      return this.meta;
   }

   public MapColor b() {
      return this.d;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockStone$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String i() {
      return this.n;
   }

   public static BlockStone$EnumType[] E() {
      return new BlockStone$EnumType[]{STONE, GRANITE, GRANITE_SMOOTH, DIORITE, DIORITE_SMOOTH, ANDESITE, ANDESITE_SMOOTH};
   }

   static {
      for (BlockStone$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
