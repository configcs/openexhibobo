package client.util;

import net.minecraft.util.EnumFacing;

// $FF: synthetic class
public class DirectionSwitchTable {
   public static final int[] valueArray = new int[EnumFacing.values().length];

   static {
      try {
         valueArray[EnumFacing.NORTH.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         valueArray[EnumFacing.EAST.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         valueArray[EnumFacing.SOUTH.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[EnumFacing.WEST.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[EnumFacing.DOWN.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[EnumFacing.UP.ordinal()] = 6;
      } catch (NoSuchFieldError var1) {
      }

   }
}
