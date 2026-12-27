package client.minecraft;

import client.minecraft.optifine.ShaderSetting;

// $FF: synthetic class
public class ShaderOptionSwitches {
   public static final int[] valueArray = new int[ShaderSetting.values().length];

   static {
      try {
         valueArray[ShaderSetting.ANTIALIASING.ordinal()] = 1;
      } catch (NoSuchFieldError var14) {
      }

      try {
         valueArray[ShaderSetting.NORMAL_MAP.ordinal()] = 2;
      } catch (NoSuchFieldError var13) {
      }

      try {
         valueArray[ShaderSetting.SPECULAR_MAP.ordinal()] = 3;
      } catch (NoSuchFieldError var12) {
      }

      try {
         valueArray[ShaderSetting.RENDER_RES_MUL.ordinal()] = 4;
      } catch (NoSuchFieldError var11) {
      }

      try {
         valueArray[ShaderSetting.SHADOW_RES_MUL.ordinal()] = 5;
      } catch (NoSuchFieldError var10) {
      }

      try {
         valueArray[ShaderSetting.HAND_DEPTH_MUL.ordinal()] = 6;
      } catch (NoSuchFieldError var9) {
      }

      try {
         valueArray[ShaderSetting.OLD_HAND_LIGHT.ordinal()] = 7;
      } catch (NoSuchFieldError var8) {
      }

      try {
         valueArray[ShaderSetting.OLD_LIGHTING.ordinal()] = 8;
      } catch (NoSuchFieldError var7) {
      }

      try {
         valueArray[ShaderSetting.TWEAK_BLOCK_DAMAGE.ordinal()] = 9;
      } catch (NoSuchFieldError var6) {
      }

      try {
         valueArray[ShaderSetting.CLOUD_SHADOW.ordinal()] = 10;
      } catch (NoSuchFieldError var5) {
      }

      try {
         valueArray[ShaderSetting.TEX_MIN_FIL_B.ordinal()] = 11;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[ShaderSetting.TEX_MAG_FIL_N.ordinal()] = 12;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[ShaderSetting.TEX_MAG_FIL_S.ordinal()] = 13;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[ShaderSetting.SHADOW_CLIP_FRUSTRUM.ordinal()] = 14;
      } catch (NoSuchFieldError var1) {
      }

   }
}
