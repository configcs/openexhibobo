package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockDoublePlant$EnumPlantType implements IStringSerializable {
   SUNFLOWER(0, "sunflower"),
   SYRINGA(1, "syringa"),
   GRASS(2, "double_grass", "grass"),
   FERN(3, "double_fern", "fern"),
   ROSE(4, "double_rose", "rose"),
   PAEONIA(5, "paeonia");

   public static final BlockDoublePlant$EnumPlantType[] META_LOOKUP = new BlockDoublePlant$EnumPlantType[values().length];
   public final int meta;
   public final String name;
   public final String i;
   public static final BlockDoublePlant$EnumPlantType[] a = C();

   BlockDoublePlant$EnumPlantType(int arg2, String arg3) {
      this(arg2, arg3, arg3);
   }

   BlockDoublePlant$EnumPlantType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.i = arg4;
   }

   public int getMeta() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockDoublePlant$EnumPlantType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String z() {
      return this.i;
   }

   public static BlockDoublePlant$EnumPlantType[] C() {
      return new BlockDoublePlant$EnumPlantType[]{SUNFLOWER, SYRINGA, GRASS, FERN, ROSE, PAEONIA};
   }

   static {
      for (BlockDoublePlant$EnumPlantType var9 : values()) {
         META_LOOKUP[var9.getMeta()] = var9;
      }
   }
}
