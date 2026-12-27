package net.minecraft.entity.item;

import net.minecraft.block.BlockRailBase$EnumRailDirection;

// $FF: synthetic class
public class EntityMinecart$1 {
   static final int[] x = new int[BlockRailBase$EnumRailDirection.values().length];

   static {
      try {
         x[BlockRailBase$EnumRailDirection.ASCENDING_EAST.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         x[BlockRailBase$EnumRailDirection.ASCENDING_WEST.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         x[BlockRailBase$EnumRailDirection.ASCENDING_NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         x[BlockRailBase$EnumRailDirection.ASCENDING_SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
