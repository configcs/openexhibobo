package client.misc;

import client.util.KeyModifier;

// $FF: synthetic class
public class KeyHandlerModifierSwitchMap {
   public static final int[] valueArray = new int[KeyModifier.values().length];

   static {
      try {
         valueArray[KeyModifier.Shift.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[KeyModifier.Control.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[KeyModifier.Alt.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }

   }
}
