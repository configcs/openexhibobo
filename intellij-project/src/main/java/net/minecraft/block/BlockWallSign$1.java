package net.minecraft.block;

import net.minecraft.util.EnumFacing;

// $FF: synthetic class
public class BlockWallSign$1 {
   static final int[] c = new int[EnumFacing.values().length];

   static {
      try {
         c[EnumFacing.NORTH.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         c[EnumFacing.SOUTH.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         c[EnumFacing.WEST.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         c[EnumFacing.EAST.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
