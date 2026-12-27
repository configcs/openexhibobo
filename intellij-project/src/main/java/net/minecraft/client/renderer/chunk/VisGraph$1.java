package net.minecraft.client.renderer.chunk;

import net.minecraft.util.EnumFacing;

// $FF: synthetic class
public class VisGraph$1 {
   static final int[] R = new int[EnumFacing.values().length];

   static {
      try {
         R[EnumFacing.DOWN.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         R[EnumFacing.UP.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         R[EnumFacing.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         R[EnumFacing.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         R[EnumFacing.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         R[EnumFacing.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError var1) {
      }

   }
}
