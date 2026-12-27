package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class GuiScreenBook$NextPageButton extends GuiButton {
   public final boolean Z;

   public GuiScreenBook$NextPageButton(int var1, int var2, int var3, boolean var4) {
      super(var1, var2, var3, 23, 13, "");
      this.Z = var4;
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         boolean var4 = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         var1.getTextureManager().bindTexture(GuiScreenBook.bookGuiTextures);
         int var5 = 0;
         int var6 = 192;
         if (var4) {
            var5 += 23;
         }

         if (!this.Z) {
            var6 += 13;
         }

         this.drawTexturedModalRect(this.xPosition, this.yPosition, var5, var6, 23, 13);
      }

   }
}
