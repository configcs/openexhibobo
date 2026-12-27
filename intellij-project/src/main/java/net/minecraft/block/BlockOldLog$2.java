package net.minecraft.block;

// $FF: synthetic class
public class BlockOldLog$2 {
   static final int[] n;
   static final int[] d = new int[BlockLog$EnumAxis.values().length];

   static {
      try {
         d[BlockLog$EnumAxis.X.ordinal()] = 1;
      } catch (NoSuchFieldError var8) {
      }

      try {
         d[BlockLog$EnumAxis.Z.ordinal()] = 2;
      } catch (NoSuchFieldError var7) {
      }

      try {
         d[BlockLog$EnumAxis.NONE.ordinal()] = 3;
      } catch (NoSuchFieldError var6) {
      }

      try {
         d[BlockLog$EnumAxis.Y.ordinal()] = 4;
      } catch (NoSuchFieldError var5) {
      }

      n = new int[BlockPlanks$EnumType.values().length];

      try {
         n[BlockPlanks$EnumType.OAK.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         n[BlockPlanks$EnumType.SPRUCE.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         n[BlockPlanks$EnumType.BIRCH.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         n[BlockPlanks$EnumType.JUNGLE.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
