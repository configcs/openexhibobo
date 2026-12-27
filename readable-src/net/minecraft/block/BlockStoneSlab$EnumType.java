package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.IStringSerializable;

public enum BlockStoneSlab$EnumType implements IStringSerializable {
   STONE(0, MapColor.stoneColor, "stone"),
   SAND(1, MapColor.sandColor, "sandstone", "sand"),
   WOOD(2, MapColor.woodColor, "wood_old", "wood"),
   COBBLESTONE(3, MapColor.stoneColor, "cobblestone", "cobble"),
   BRICK(4, MapColor.redColor, "brick"),
   SMOOTHBRICK(5, MapColor.stoneColor, "stone_brick", "smoothStoneBrick"),
   NETHERBRICK(6, MapColor.J, "nether_brick", "netherBrick"),
   QUARTZ(7, MapColor.quartzColor, "quartz");

   public static final BlockStoneSlab$EnumType[] META_LOOKUP = new BlockStoneSlab$EnumType[values().length];
   public final int meta;
   public final MapColor i;
   public final String name;
   public final String O;
   public static final BlockStoneSlab$EnumType[] Q = C();

   BlockStoneSlab$EnumType(int arg2, MapColor arg3, String arg4) {
      this(arg2, arg3, arg4, arg4);
   }

   BlockStoneSlab$EnumType(int arg2, MapColor arg3, String arg4, String arg5) {
      this.meta = arg2;
      this.i = arg3;
      this.name = arg4;
      this.O = arg5;
   }

   public int getMetadata() {
      return this.meta;
   }

   public MapColor M() {
      return this.i;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockStoneSlab$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String Z() {
      return this.O;
   }

   public static BlockStoneSlab$EnumType[] C() {
      return new BlockStoneSlab$EnumType[]{STONE, SAND, WOOD, COBBLESTONE, BRICK, SMOOTHBRICK, NETHERBRICK, QUARTZ};
   }

   static {
      for (BlockStoneSlab$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
