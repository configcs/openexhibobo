package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockRedstoneComparator$Mode implements IStringSerializable {
   COMPARE("compare"),
   SUBTRACT("subtract");

   public final String name;
   public static final BlockRedstoneComparator$Mode[] $VALUES = Q();

   BlockRedstoneComparator$Mode(String arg2) {
      this.name = arg2;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockRedstoneComparator$Mode[] Q() {
      return new BlockRedstoneComparator$Mode[]{COMPARE, SUBTRACT};
   }
}
