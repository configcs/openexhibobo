package net.minecraft.block;

// $FF: synthetic class
public class BlockNewLog$2 {
   static final int[] k;
   static final int[] Z = new int[BlockLog$EnumAxis.values().length];

   static {
      try {
         Z[BlockLog$EnumAxis.X.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         Z[BlockLog$EnumAxis.Z.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         Z[BlockLog$EnumAxis.NONE.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         Z[BlockLog$EnumAxis.Y.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      k = new int[BlockPlanks$EnumType.values().length];

      try {
         k[BlockPlanks$EnumType.ACACIA.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         k[BlockPlanks$EnumType.DARK_OAK.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
