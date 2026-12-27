package client.misc;

import client.gui.altmanager.AltStatus;

// $FF: synthetic class
public class YqEnumSwitchMap {
   public static final int[] valueArray = new int[AltStatus.values().length];

   static {
      try {
         valueArray[AltStatus.Unchecked.ordinal()] = 1;
      } catch (NoSuchFieldError var5) {
      }

      try {
         valueArray[AltStatus.Working.ordinal()] = 2;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[AltStatus.Banned.ordinal()] = 3;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[AltStatus.NotWorking.ordinal()] = 4;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[AltStatus.TempBan.ordinal()] = 5;
      } catch (NoSuchFieldError var1) {
      }

   }
}
