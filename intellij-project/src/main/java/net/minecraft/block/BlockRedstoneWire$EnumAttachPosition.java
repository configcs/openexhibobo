package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockRedstoneWire$EnumAttachPosition implements IStringSerializable {
   UP("up"),
   SIDE("side"),
   NONE("none");

   public final String name;
   public static final BlockRedstoneWire$EnumAttachPosition[] $VALUES = d();

   BlockRedstoneWire$EnumAttachPosition(String arg2) {
      this.name = arg2;
   }

   @Override
   public String toString() {
      return this.getName();
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockRedstoneWire$EnumAttachPosition[] d() {
      return new BlockRedstoneWire$EnumAttachPosition[]{UP, SIDE, NONE};
   }
}
