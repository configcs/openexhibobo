package net.minecraft.block;

// $FF: synthetic class
public class BlockRailPowered$2 {
   static final int[] N = new int[BlockRailBase$EnumRailDirection.values().length];

   static {
      try {
         N[BlockRailBase$EnumRailDirection.NORTH_SOUTH.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         N[BlockRailBase$EnumRailDirection.EAST_WEST.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         N[BlockRailBase$EnumRailDirection.ASCENDING_EAST.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         N[BlockRailBase$EnumRailDirection.ASCENDING_WEST.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         N[BlockRailBase$EnumRailDirection.ASCENDING_NORTH.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         N[BlockRailBase$EnumRailDirection.ASCENDING_SOUTH.ordinal()] = 6;
      } catch (NoSuchFieldError var1) {
      }

   }
}
