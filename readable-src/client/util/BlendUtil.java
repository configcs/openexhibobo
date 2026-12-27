package client.util;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.src.Config;

public class BlendUtil {
   public static final int ALPHA = 0;
   public static final int ADD = 1;
   public static final int SUBTRACT = 2;
   public static final int MULTIPLY = 3;
   public static final int DODGE = 4;
   public static final int BURN = 5;
   public static final int SCREEN = 6;
   public static final int OVERLAY = 7;
   public static final int REPLACE = 8;
   public static final int DEFAULT_BLEND = 1;

   public static int parseBlendMode(String var0) {
      if (var0 == null) {
         return 1;
      } else {
         var0 = var0.toLowerCase().trim();
         if (var0.equals("alpha")) {
            return 0;
         } else if (var0.equals("add")) {
            return 1;
         } else if (var0.equals("subtract")) {
            return 2;
         } else if (var0.equals("multiply")) {
            return 3;
         } else if (var0.equals("dodge")) {
            return 4;
         } else if (var0.equals("burn")) {
            return 5;
         } else if (var0.equals("screen")) {
            return 6;
         } else if (var0.equals("overlay")) {
            return 7;
         } else if (var0.equals("replace")) {
            return 8;
         } else {
            Config.warn("Unknown blend: " + var0);
            return 1;
         }
      }
   }

   public static void applyBlend(int var0, float var1) {
      switch (var0) {
         case 0:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var1);
         case 1:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var1);
         case 2:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(775, 0);
            GlStateManager.color(var1, var1, var1, 1.0F);
         case 3:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(774, 771);
            GlStateManager.color(var1, var1, var1, var1);
         case 4:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(1, 1);
            GlStateManager.color(var1, var1, var1, 1.0F);
         case 5:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(0, 769);
            GlStateManager.color(var1, var1, var1, 1.0F);
         case 6:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(1, 769);
            GlStateManager.color(var1, var1, var1, 1.0F);
         case 7:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(774, 768);
            GlStateManager.color(var1, var1, var1, 1.0F);
         case 8:
            GlStateManager.enableAlpha();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, var1);
         default:
            GlStateManager.enableTexture2D();
      }
   }

   public static void applyBlend(float var0) {
      GlStateManager.disableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 1);
      GlStateManager.color(1.0F, 1.0F, 1.0F, var0);
   }
}
