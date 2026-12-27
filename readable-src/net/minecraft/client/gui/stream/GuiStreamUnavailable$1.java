package net.minecraft.client.gui.stream;

import net.minecraft.client.stream.IStream$AuthFailureReason;
import net.minecraft.util.Util$EnumOS;

// $FF: synthetic class
public class GuiStreamUnavailable$1 {
   static final int[] B;
   static final int[] P = new int[IStream$AuthFailureReason.values().length];

   static {
      try {
         P[IStream$AuthFailureReason.INVALID_TOKEN.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         P[IStream$AuthFailureReason.ERROR.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      B = new int[Util$EnumOS.values().length];

      try {
         B[Util$EnumOS.WINDOWS.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         B[Util$EnumOS.OSX.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
