package net.minecraft.client.renderer.vertex;

// $FF: synthetic class
public class VertexFormat$1 {
   static final int[] J = new int[VertexFormatElement$EnumUsage.values().length];

   static {
      try {
         J[VertexFormatElement$EnumUsage.NORMAL.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         J[VertexFormatElement$EnumUsage.COLOR.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         J[VertexFormatElement$EnumUsage.UV.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }

   }
}
