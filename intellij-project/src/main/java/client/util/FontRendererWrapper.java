package client.util;

import net.minecraft.client.Minecraft;

public class FontRendererWrapper {
   public FontManager fontManager;
   public boolean minecraftFont;

   public FontRendererWrapper(FontManager var1) {
      this.fontManager = var1;
   }

   public void drawStringWithShadow(String var1, double var2, double var4, int var6) {
      if (this.minecraftFont) {
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var1, var2, var4, var6);
      } else {
         this.fontManager.drawStringWithShadow(var1, var2, var4, var6);
      }

   }

   public void drawString(String var1, double var2, double var4, int var6) {
      if (this.minecraftFont) {
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var1, (float)var2, (float)var4, var6);
      } else {
         this.fontManager.drawString(var1, var2, var4, var6);
      }

   }

   public void drawStringWithOutline(String var1, float var2, float var3, int var4, int var5) {
      if (this.minecraftFont) {
         RenderUtil.drawOutlinedText(var1, var2, var3, var4);
      } else {
         this.fontManager.drawStringWithOutline(var1, (double)var2, (double)var3, var4, var5);
      }

   }

   public float getFontHeight(String var1) {
      return this.minecraftFont ? (float)Minecraft.getMinecraft().fontRendererObj.getStringWidthCached(var1) : this.fontManager.getStringWidth(var1);
   }

   public float getStringWidth(String var1) {
      return this.minecraftFont ? (float)Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT : this.fontManager.getStringHeight(var1);
   }
}
