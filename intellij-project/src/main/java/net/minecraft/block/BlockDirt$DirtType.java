package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockDirt$DirtType implements IStringSerializable {
   DIRT(0, "dirt", "default", MapColor.dirtColor),
   COARSE_DIRT(1, "coarse_dirt", "coarse", MapColor.dirtColor),
   PODZOL(2, "podzol", MapColor.obsidianColor);

   public static final BlockDirt$DirtType[] METADATA_LOOKUP = new BlockDirt$DirtType[values().length];
   public final int metadata;
   public final String name;
   public final String z;
   public final MapColor b;
   public static final BlockDirt$DirtType[] R = H();

   BlockDirt$DirtType(int arg2, String arg3, MapColor arg4) {
      this(arg2, arg3, arg3, arg4);
   }

   BlockDirt$DirtType(int arg2, String arg3, String arg4, MapColor arg5) {
      this.metadata = arg2;
      this.name = arg3;
      this.z = arg4;
      this.b = arg5;
   }

   public int getMetadata() {
      return this.metadata;
   }

   public String I() {
      return this.z;
   }

   public MapColor I2() {
      return this.b;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockDirt$DirtType byMetadata(int var0) {
      if (var0 < 0 || var0 >= METADATA_LOOKUP.length) {
         var0 = 0;
      }

      return METADATA_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockDirt$DirtType[] H() {
      return new BlockDirt$DirtType[]{DIRT, COARSE_DIRT, PODZOL};
   }

   static {
      for (BlockDirt$DirtType var9 : values()) {
         METADATA_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
