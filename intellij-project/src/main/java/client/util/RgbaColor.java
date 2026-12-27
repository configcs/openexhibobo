package client.util;

import com.google.gson.annotations.Expose;

public class RgbaColor {
   @Expose
   public int value;
   @Expose
   public int value_2;
   @Expose
   public int value_3;
   @Expose
   public int value_4;

   public RgbaColor(int var1, int var2, int var3, int var4) {
      this.value = var1;
      this.value_2 = var2;
      this.value_3 = var3;
      this.value_4 = var4;
   }

   public RgbaColor(int var1, int var2, int var3) {
      this(var1, var2, var3, 225);
   }

   public RgbaColor(int var1) {
      this(var1, var1, var1);
   }

   public RgbaColor(int var1, int var2) {
      this(var1, var1, var1, var2);
   }

   public void setColor(int var1, int var2, int var3, int var4) {
      this.value = var1;
      this.value_2 = var2;
      this.value_3 = var3;
      this.value_4 = var4;
   }

   public void setRed(int var1) {
      this.value = var1;
      this.setColor(var1, this.value_2, this.value_3, this.value_4);
   }

   public void setGreen(int var1) {
      this.value_2 = var1;
      this.setColor(this.value, var1, this.value_3, this.value_4);
   }

   public void setBlue(int var1) {
      this.value_3 = var1;
      this.setColor(this.value, this.value_2, var1, this.value_4);
   }

   public void setAlpha(int var1) {
      this.value_4 = var1;
      this.setColor(this.value, this.value_2, this.value_3, var1);
   }

   public int getRed() {
      return this.value;
   }

   public int getGreen() {
      return this.value_2;
   }

   public int getBlue() {
      return this.value_3;
   }

   public int getAlpha() {
      return this.value_4;
   }

   public int toRgbaInt() {
      return ColorUtil.toArgb(this.value, this.value_2, this.value_3, this.value_4);
   }
}
