package net.minecraft.client.renderer.tileentity;

import net.minecraft.util.EnumFacing;

// $FF: synthetic class
public class TileEntitySkullRenderer$1 {
   static final int[] E = new int[EnumFacing.values().length];

   static {
      try {
         E[EnumFacing.NORTH.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         E[EnumFacing.SOUTH.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         E[EnumFacing.WEST.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         E[EnumFacing.EAST.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
