package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockPlanks$EnumType implements IStringSerializable {
   OAK(0, "oak", MapColor.woodColor),
   SPRUCE(1, "spruce", MapColor.obsidianColor),
   BIRCH(2, "birch", MapColor.sandColor),
   JUNGLE(3, "jungle", MapColor.dirtColor),
   ACACIA(4, "acacia", MapColor.adobeColor),
   DARK_OAK(5, "dark_oak", "big_oak", MapColor.brownColor);

   public static final BlockPlanks$EnumType[] META_LOOKUP = new BlockPlanks$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String T;
   public final MapColor mapColor;
   public static final BlockPlanks$EnumType[] j = U();

   BlockPlanks$EnumType(int arg2, String arg3, MapColor arg4) {
      this(arg2, arg3, arg3, arg4);
   }

   BlockPlanks$EnumType(int arg2, String arg3, String arg4, MapColor arg5) {
      this.meta = arg2;
      this.name = arg3;
      this.T = arg4;
      this.mapColor = arg5;
   }

   public int getMetadata() {
      return this.meta;
   }

   public MapColor getMapColor() {
      return this.mapColor;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockPlanks$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String q() {
      return this.T;
   }

   public static BlockPlanks$EnumType[] U() {
      return new BlockPlanks$EnumType[]{OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK};
   }

   static {
      for (BlockPlanks$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
