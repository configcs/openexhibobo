package net.minecraft.client.renderer.block.model;

import net.minecraft.util.EnumFacing;

// $FF: synthetic class
public class BlockPart$1 {
   static final int[] A = new int[EnumFacing.values().length];

   static {
      try {
         A[EnumFacing.DOWN.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         A[EnumFacing.UP.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         A[EnumFacing.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         A[EnumFacing.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         A[EnumFacing.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         A[EnumFacing.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError var1) {
      }

   }
}
