package client.gui.component;

import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

public class PasswordField extends CustomTextField {
   public static final long CURSOR_COLOR = -4522316639583022896L;

   public PasswordField(FontRenderer var1, int var2, int var3, int var4, int var5) {
      super(var1, var2, var3, var4, var5);
   }

   public void drawTextBox() {
      if (this.isVisible()) {
         int var2 = this.isEnabled ? ColorUtil.toArgb(148, 184, 4) : this.disabledColor;
         int var3 = this.cursorPosition - this.lineScrollOffset;
         int var4 = this.selectionEnd - this.lineScrollOffset;
         String var5 = this.fontRenderer.trimStringToWidth(this.text.substring(this.lineScrollOffset).replaceAll("(?s).", "*"), this.getInnerWidth());
         boolean var6 = var3 >= 0 && var3 <= var5.length();
         boolean var7 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && var6;
         int var8 = this.xPosition + 4;
         float var9 = (float)this.yPosition + (float)(this.height - 8) / 2.0F - 0.5F;
         int var10 = var8;
         if (var4 > var5.length()) {
            var4 = var5.length();
         }

         if (var5.length() > 0) {
            String var11 = var6 ? var5.substring(0, var3) : var5;
            RenderUtil.drawOutlinedText(var11, (float)var8, var9, ColorUtil.grayscale(0));
            var10 = this.fontRenderer.drawStringWithShadow(var11, (float)var8, var9, var2);
         }

         boolean var14 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int var12 = var10;
         if (!var6) {
            var12 = var3 > 0 ? var8 + this.width : var8;
         } else if (var14) {
            var12 = var10 - 1;
         }

         if (var5.length() > 0 && var6 && var3 < var5.length()) {
            RenderUtil.drawOutlinedText(var5.substring(var3).replaceAll("(?s).", "*"), (float)var10, var9, ColorUtil.grayscale(0));
            this.fontRenderer.drawStringWithShadow(var5.substring(var3).replaceAll("(?s).", "*"), (float)var10, var9, var2);
         }

         if (var7) {
            if (var14) {
               Gui.H((float)var12, var9 - 1.0F, (float)(var12 + 1), var9 + 1.0F + (float)this.fontRenderer.FONT_HEIGHT, (int)CURSOR_COLOR);
            } else {
               RenderUtil.drawOutlinedText("_", (float)var12, var9, ColorUtil.grayscale(0));
               this.fontRenderer.drawStringWithShadow("_", (float)var12, var9, var2);
            }
         }

         if (var4 != var3) {
            int var13 = var8 + this.fontRenderer.getStringWidthCached(var5.substring(0, var4));
            this.drawSelectionBox(var12, (int)var9 - 1, var13 - 1, (int)var9 + 1 + this.fontRenderer.FONT_HEIGHT);
         }
      }

   }
}
