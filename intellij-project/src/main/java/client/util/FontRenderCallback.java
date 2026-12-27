package client.util;

public interface FontRenderCallback {
   void drawText(TTFFontRenderer var1, String var2, float var3, float var4, int var5, boolean var6, boolean var7);

   default void drawTextWithShadow(TTFFontRenderer var1, String var2, float var3, float var4, int var5) {
      int var6 = (var5 & 16579836) >> 2 | var5 & -16777216;
      this.drawText(var1, var2, var3 + 0.5F, var4 + 0.5F, var6, true, false);
      this.drawText(var1, var2, var3, var4, var5, false, false);
   }

   default void drawPlainText(TTFFontRenderer var1, String var2, float var3, float var4, int var5) {
      this.drawText(var1, var2, var3, var4, var5, false, false);
   }

   default void drawSmoothText(TTFFontRenderer var1, String var2, float var3, float var4, int var5) {
      this.drawText(var1, var2, var3, var4, var5, false, true);
   }

   default void drawSmoothShadowText(TTFFontRenderer var1, String var2, float var3, float var4, int var5) {
      int var6 = (var5 & 16579836) >> 2 | var5 & -16777216;
      this.drawText(var1, var2, var3 + 0.5F, var4 + 0.5F, var6, true, true);
      this.drawText(var1, var2, var3, var4, var5, false, true);
   }

   default void drawCenteredText(TTFFontRenderer var1, String var2, float var3, float var4, int var5, boolean var6, boolean var7) {
      float var8 = var1.getStringWidth(var2);
      this.drawText(var1, var2, var3 - var8 / 2.0F, var4, var5, var6, var7);
   }

   default void drawCenteredTextWithShadow(TTFFontRenderer var1, String var2, float var3, float var4, int var5) {
      float var6 = var1.getStringWidth(var2);
      this.drawTextWithShadow(var1, var2, var3 - var6 / 2.0F, var4, var5);
   }
}
