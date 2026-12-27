package client.minecraft;

import client.minecraft.optifine.ShaderSetting;
import client.util.GlTextureTarget;
import client.util.ShaderProgramType;
import net.minecraft.util.EnumWorldBlockLayer;

// $FF: synthetic class
public class ShaderSwitchMap {
   static final int[] valueArray;
   static final int[] valueArray_2;
   static final int[] valueArray_3;
   static final int[] valueArray_4 = new int[ShaderProgramType.values().length];

   static {
      try {
         valueArray_4[ShaderProgramType.GBUFFERS.ordinal()] = 1;
      } catch (NoSuchFieldError var30) {
      }

      try {
         valueArray_4[ShaderProgramType.DEFERRED.ordinal()] = 2;
      } catch (NoSuchFieldError var29) {
      }

      try {
         valueArray_4[ShaderProgramType.COMPOSITE.ordinal()] = 3;
      } catch (NoSuchFieldError var28) {
      }

      try {
         valueArray_4[ShaderProgramType.SHADOW.ordinal()] = 4;
      } catch (NoSuchFieldError var27) {
      }

      valueArray_3 = new int[EnumWorldBlockLayer.values().length];

      try {
         valueArray_3[EnumWorldBlockLayer.SOLID.ordinal()] = 1;
      } catch (NoSuchFieldError var26) {
      }

      try {
         valueArray_3[EnumWorldBlockLayer.CUTOUT.ordinal()] = 2;
      } catch (NoSuchFieldError var25) {
      }

      try {
         valueArray_3[EnumWorldBlockLayer.CUTOUT_MIPPED.ordinal()] = 3;
      } catch (NoSuchFieldError var24) {
      }

      try {
         valueArray_3[EnumWorldBlockLayer.TRANSLUCENT.ordinal()] = 4;
      } catch (NoSuchFieldError var23) {
      }

      valueArray_2 = new int[GlTextureTarget.values().length];

      try {
         valueArray_2[GlTextureTarget.TEXTURE_1D.ordinal()] = 1;
      } catch (NoSuchFieldError var22) {
      }

      try {
         valueArray_2[GlTextureTarget.TEXTURE_2D.ordinal()] = 2;
      } catch (NoSuchFieldError var21) {
      }

      try {
         valueArray_2[GlTextureTarget.TEXTURE_3D.ordinal()] = 3;
      } catch (NoSuchFieldError var20) {
      }

      try {
         valueArray_2[GlTextureTarget.TEXTURE_RECTANGLE.ordinal()] = 4;
      } catch (NoSuchFieldError var19) {
      }

      valueArray = new int[ShaderSetting.values().length];

      try {
         valueArray[ShaderSetting.ANTIALIASING.ordinal()] = 1;
      } catch (NoSuchFieldError var18) {
      }

      try {
         valueArray[ShaderSetting.NORMAL_MAP.ordinal()] = 2;
      } catch (NoSuchFieldError var17) {
      }

      try {
         valueArray[ShaderSetting.SPECULAR_MAP.ordinal()] = 3;
      } catch (NoSuchFieldError var16) {
      }

      try {
         valueArray[ShaderSetting.RENDER_RES_MUL.ordinal()] = 4;
      } catch (NoSuchFieldError var15) {
      }

      try {
         valueArray[ShaderSetting.SHADOW_RES_MUL.ordinal()] = 5;
      } catch (NoSuchFieldError var14) {
      }

      try {
         valueArray[ShaderSetting.HAND_DEPTH_MUL.ordinal()] = 6;
      } catch (NoSuchFieldError var13) {
      }

      try {
         valueArray[ShaderSetting.CLOUD_SHADOW.ordinal()] = 7;
      } catch (NoSuchFieldError var12) {
      }

      try {
         valueArray[ShaderSetting.OLD_HAND_LIGHT.ordinal()] = 8;
      } catch (NoSuchFieldError var11) {
      }

      try {
         valueArray[ShaderSetting.OLD_LIGHTING.ordinal()] = 9;
      } catch (NoSuchFieldError var10) {
      }

      try {
         valueArray[ShaderSetting.SHADER_PACK.ordinal()] = 10;
      } catch (NoSuchFieldError var9) {
      }

      try {
         valueArray[ShaderSetting.TWEAK_BLOCK_DAMAGE.ordinal()] = 11;
      } catch (NoSuchFieldError var8) {
      }

      try {
         valueArray[ShaderSetting.SHADOW_CLIP_FRUSTRUM.ordinal()] = 12;
      } catch (NoSuchFieldError var7) {
      }

      try {
         valueArray[ShaderSetting.TEX_MIN_FIL_B.ordinal()] = 13;
      } catch (NoSuchFieldError var6) {
      }

      try {
         valueArray[ShaderSetting.TEX_MIN_FIL_N.ordinal()] = 14;
      } catch (NoSuchFieldError var5) {
      }

      try {
         valueArray[ShaderSetting.TEX_MIN_FIL_S.ordinal()] = 15;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[ShaderSetting.TEX_MAG_FIL_B.ordinal()] = 16;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[ShaderSetting.TEX_MAG_FIL_N.ordinal()] = 17;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[ShaderSetting.TEX_MAG_FIL_S.ordinal()] = 18;
      } catch (NoSuchFieldError var1) {
      }

   }
}
