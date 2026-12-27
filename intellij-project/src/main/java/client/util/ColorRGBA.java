package client.util;

import client.command.ColorPaletteDebug;

public class ColorRGBA {
   public int red;
   public int green;
   public int blue;
   public int alpha;

   public ColorRGBA(int var1, int var2, int var3, int var4) {
      this.red = var1;
      this.green = var2;
      this.blue = var3;
      this.alpha = var4;
   }

   public int getRed() {
      return this.red;
   }

   public int getGreen() {
      return this.green;
   }

   public int getBlue() {
      return this.blue;
   }

   public int getAlpha() {
      return this.alpha;
   }

   public void setRed(int var1) {
      this.red = var1;
   }

   public void setGreen(int var1) {
      this.green = var1;
   }

   public void setBlue(int var1) {
      this.blue = var1;
   }

   public void setAlpha(int var1) {
      this.alpha = var1;
   }

   public int toArgb() {
      return ColorUtil.toArgb(this.red, this.green, this.blue, this.alpha);
   }

   public void set(int var1, int var2, int var3, int var4) {
      this.red = var1;
      this.green = var2;
      this.blue = var3;
      this.alpha = var4;
      ColorPaletteDebug.savePalette();
   }
}
