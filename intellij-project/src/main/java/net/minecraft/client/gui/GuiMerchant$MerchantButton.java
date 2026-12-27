package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class GuiMerchant$MerchantButton extends GuiButton {
   public final boolean v;

   public GuiMerchant$MerchantButton(int var1, int var2, int var3, boolean var4) {
      super(var1, var2, var3, 12, 19, "");
      this.v = var4;
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         var1.getTextureManager().bindTexture(GuiMerchant.MERCHANT_GUI_TEXTURE);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         boolean var5 = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         int var6 = 0;
         int var7 = 176;
         if (!this.enabled) {
            var7 += this.width * 2;
         } else if (var5) {
            var7 += this.width;
         }

         if (!this.v) {
            var6 += this.height;
         }

         this.drawTexturedModalRect(this.xPosition, this.yPosition, var7, var6, this.width, this.height);
      }

   }
}
