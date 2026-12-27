package net.minecraft.client.renderer;

import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;

// $FF: synthetic class
public class WorldVertexBufferUploader$1 {
   static final int[] r = new int[VertexFormatElement$EnumUsage.values().length];

   static {
      try {
         r[VertexFormatElement$EnumUsage.POSITION.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         r[VertexFormatElement$EnumUsage.UV.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         r[VertexFormatElement$EnumUsage.COLOR.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         r[VertexFormatElement$EnumUsage.NORMAL.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
