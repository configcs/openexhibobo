package client.util;

import client.minecraft.MinecraftHolder;
import client.module.LegacyCategory;
import java.awt.Color;

public final class ThemeColors {
   public static final int CYCLE_DIVISOR = 11;
   public static final int CYCLE_PERIOD_TICKS = 110;
   public static final Integer[] intValArray = new Integer[]{null, null, null, null, 110, null, null, null, 11, null, null, null};
   public static final long CYCLE_PERIOD_MS = 110L;

   public ThemeColors() {
   }

   public static int getIntForLegacyCategory(LegacyCategory var0) {
      if (var0 == null) {
         return -1;
      } else {
         String var2 = var0.getText();
         byte var3 = -1;
         switch (var2.hashCode()) {
            case 2024008468:
               if (!var2.equals("Combat")) {
                  break;
               }

               var3 = 0;
            case 76517104:
               if (!var2.equals("Other")) {
                  break;
               }

               var3 = 1;
            case 2131753235:
               if (!var2.equals("Visuals")) {
                  break;
               }

               var3 = 2;
            case -39033649:
               if (!var2.equals("Movement")) {
                  break;
               }

               var3 = 3;
            case -1901885695:
               if (var2.equals("Player")) {
                  var3 = 4;
               }
         }

         switch (var3) {
            case 0 -> {
               return -4042164;
            }
            case 1 -> {
               return -13911383;
            }
            case 2 -> {
               return -1781619;
            }
            case 3 -> {
               return -4927508;
            }
            case 4 -> {
               return -8921737;
            }
            default -> {
               return -1;
            }
         }
      }
   }

   public static int getIntForLegacyCategory_2(LegacyCategory var0) {
      if (var0 == null) {
         return -1;
      } else {
         switch (var0.getText()) {
            case "Combat" -> {
               return 14383267;
            }
            case "Visuals" -> {
               return 16759697;
            }
            case "Player" -> {
               return 14730738;
            }
            case "Movement" -> {
               return 6003148;
            }
            case "Other" -> {
               return 12902649;
            }
            default -> {
               return -1;
            }
         }
      }
   }

   public static int interpolateColor(int var0, int var1, double var2) {
      int var4 = var0 >> 16;
      int var5 = var0 >> 8 & 255;
      int var6 = var0 & 255;
      var4 += (int)((double)((var1 >> 16) - var4) * var2);
      var5 += (int)((double)((var1 >> 8 & 255) - var5) * var2);
      var6 += (int)((double)((var1 & 255) - var6) * var2);
      return var4 << 16 | var5 << 8 | var6;
   }

   public static int getAstolfoColor(int var0, boolean var1) {
      double var3 = Math.ceil((double)(System.currentTimeMillis() - (long)var0 * CYCLE_PERIOD_MS)) / (double)11.0F;
      var3 %= (double)360.0F;
      float var5 = (float)(var3 / (double)360.0F);
      float var6 = var5 < 0.5F ? -var5 : var5;
      ColorRGBA var7 = ColorPalette.colorRGBA_7;
      float[] var8 = Color.RGBtoHSB(var7.getRed(), var7.getGreen(), var7.getBlue(), (float[])null);
      float var9 = var8[1];
      float var10 = var8[2];
      if (var1) {
         var9 = Math.min(0.36F, var9 * 0.9F);
         var10 = Math.min(1.0F, var10 * 0.9F + 0.1F);
      }

      Color var11 = Color.getHSBColor(var6, var9, var10);
      return ColorUtil.toArgb(var11.getRed(), var11.getGreen(), var11.getBlue(), 255);
   }

   public static int getAstolfoColor(int var0) {
      return getAstolfoColor(var0, false);
   }

   public static int getThemeColor(String var0, float var1, int var2, int var3, boolean var4) {
      return getThemeColor(var0, var1, var2, var3, var4, 0);
   }

   public static int getThemeColor(String var0, float var1, int var2, int var3, boolean var4, int var5) {
      if (var0 != null && var0.equalsIgnoreCase("Astolfo")) {
         return getAstolfoColor(var5, var4);
      } else {
         int var7 = ColorUtil.withAlpha(net.minecraft.util.MathHelper.hsvToRGB(var1 / 255.0F % 1.0F, 0.55F, 0.9F), 255);
         if (var4 && var0 != null && var0.equalsIgnoreCase("Rainbow")) {
            var7 = ColorUtil.withAlpha(net.minecraft.util.MathHelper.hsvToRGB(var1 / 255.0F % 1.0F, 0.3F, 0.9F), 255);
         }

         boolean var8 = var0 != null && var0.equalsIgnoreCase("Rainbow");
         boolean var9 = var0 != null && var0.equalsIgnoreCase("Custom");
         boolean var10 = var0 != null && (var0.equalsIgnoreCase("Fade") || var0.equalsIgnoreCase("Gradient"));
         if (var10 && MinecraftHolder.mc.thePlayer != null) {
            double var11 = (double)(MinecraftHolder.mc.thePlayer.ticksExisted * 10 * var3 + var2 * 7) / (double)255.0F % (double)2.0F;
            if (var11 > (double)1.0F) {
               var11 = (double)1.0F - (var11 - (double)1.0F);
            }

            int var13 = ColorPalette.colorRGBA_7.red;
            int var14 = ColorPalette.colorRGBA_7.green;
            int var15 = ColorPalette.colorRGBA_7.blue;
            int var16 = ColorPalette.colorRGBA_8.red;
            int var17 = ColorPalette.colorRGBA_8.green;
            int var18 = ColorPalette.colorRGBA_8.blue;
            if (var0.equalsIgnoreCase("Gradient")) {
               var7 = interpolateColor(ColorUtil.toArgb(var16, var17, var18), ColorUtil.toArgb(var13, var14, var15), var11);
            } else {
               var7 = interpolateColor(ColorUtil.toArgb((int)((double)var13 * 0.6), (int)((double)var14 * 0.6), (int)((double)var15 * 0.6)), ColorUtil.toArgb(var13, var14, var15), var11);
            }
         }

         return var10 ? var7 : (var8 ? var7 : (var9 ? ColorPalette.colorRGBA_7.toArgb() : ColorUtil.grayscale(255, 220)));
      }
   }
}
