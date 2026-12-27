package client.util;

import net.minecraft.util.Util$EnumOS;

// $FF: synthetic class
public class OperatingSystemSwitchMap {
   public static final int[] valueArray = new int[Util$EnumOS.values().length];

   static {
      try {
         valueArray[Util$EnumOS.WINDOWS.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[Util$EnumOS.OSX.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[Util$EnumOS.LINUX.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }

   }
}
