package net.minecraft.util;

public enum EnumFacing$AxisDirection {
   POSITIVE(1, "Towards positive"),
   NEGATIVE(-1, "Towards negative");

   public final int offset;
   public final String description;
   public static final EnumFacing$AxisDirection[] $VALUES = n();

   EnumFacing$AxisDirection(int arg2, String arg3) {
      this.offset = arg2;
      this.description = arg3;
   }

   public int getOffset() {
      return this.offset;
   }

   @Override
   public String toString() {
      return this.description;
   }

   public static EnumFacing$AxisDirection[] n() {
      return new EnumFacing$AxisDirection[]{POSITIVE, NEGATIVE};
   }
}
