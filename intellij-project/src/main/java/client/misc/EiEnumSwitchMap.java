package client.misc;

import client.gui.GuiTheme;

// $FF: synthetic class
public class EiEnumSwitchMap {
   public static final int[] valueArray = new int[GuiTheme.values().length];

   static {
      try {
         valueArray[GuiTheme.ETB.ordinal()] = 1;
      } catch (NoSuchFieldError var9) {
      }

      try {
         valueArray[GuiTheme.VIRTUE.ordinal()] = 2;
      } catch (NoSuchFieldError var8) {
      }

      try {
         valueArray[GuiTheme.VIRTUE6.ordinal()] = 3;
      } catch (NoSuchFieldError var7) {
      }

      try {
         valueArray[GuiTheme.VAPE.ordinal()] = 4;
      } catch (NoSuchFieldError var6) {
      }

      try {
         valueArray[GuiTheme.MODERN.ordinal()] = 5;
      } catch (NoSuchFieldError var5) {
      }

      try {
         valueArray[GuiTheme.OLD.ordinal()] = 6;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[GuiTheme.REMIX.ordinal()] = 7;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[GuiTheme.NOVOLINE.ordinal()] = 8;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[GuiTheme.ASTOLFO.ordinal()] = 9;
      } catch (NoSuchFieldError var1) {
      }

   }
}
