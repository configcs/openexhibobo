package client.minecraft;

import client.util.GlTextureTarget;

// $FF: synthetic class
public class TextureTypeSwitches {
   static final int[] valueArray = new int[GlTextureTarget.values().length];

   static {
      try {
         valueArray[GlTextureTarget.TEXTURE_1D.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[GlTextureTarget.TEXTURE_2D.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[GlTextureTarget.TEXTURE_3D.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[GlTextureTarget.TEXTURE_RECTANGLE.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
