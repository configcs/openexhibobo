package client.util;

import java.awt.Color;

public class ColorUtil {
   public static int getIntForColor(Color var0) {
      return toArgb(var0.getRed(), var0.getGreen(), var0.getBlue(), var0.getAlpha());
   }

   public static int toArgb(Color var0, int var1) {
      return toArgb(var0.getRed(), var0.getGreen(), var0.getBlue(), net.minecraft.util.MathHelper.clamp_int(var1, 0, 255));
   }

   public static int grayscale(int var0) {
      return toArgb(var0, var0, var0, 255);
   }

   public static int grayscale(int var0, int var1) {
      return toArgb(var0, var0, var0, var1);
   }

   public static int toArgb(int var0, int var1, int var2) {
      return toArgb(var0, var1, var2, 255);
   }

   public static int toArgb(int var0, int var1, int var2, int var3) {
      int var4 = 0;
      var4 |= net.minecraft.util.MathHelper.clamp_int(var3, 0, 255) << 24;
      var4 |= net.minecraft.util.MathHelper.clamp_int(var0, 0, 255) << 16;
      var4 |= net.minecraft.util.MathHelper.clamp_int(var1, 0, 255) << 8;
      var4 |= net.minecraft.util.MathHelper.clamp_int(var2, 0, 255);
      return var4;
   }

   public static int withAlpha(int var0, int var1) {
      int var2 = var0 >> 16 & 255;
      int var3 = var0 >> 8 & 255;
      int var4 = var0 & 255;
      return toArgb(var2, var3, var4, net.minecraft.util.MathHelper.clamp_int(var1, 0, 255));
   }
}
