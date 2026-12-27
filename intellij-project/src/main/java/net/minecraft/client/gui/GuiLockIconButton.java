package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class GuiLockIconButton extends GuiButton {
   public boolean W = false;

   public GuiLockIconButton(int var1, int var2, int var3) {
      super(var1, var2, var3, 20, 20, "");
   }

   public boolean k() {
      return this.W;
   }

   public void e(boolean var1) {
      this.W = var1;
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         var1.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         boolean var5 = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         GuiLockIconButton$Icon var6;
         if (this.W) {
            if (!this.enabled) {
               var6 = GuiLockIconButton$Icon.LOCKED_DISABLED;
            } else if (var5) {
               var6 = GuiLockIconButton$Icon.LOCKED_HOVER;
            } else {
               var6 = GuiLockIconButton$Icon.LOCKED;
            }
         } else if (!this.enabled) {
            var6 = GuiLockIconButton$Icon.UNLOCKED_DISABLED;
         } else if (var5) {
            var6 = GuiLockIconButton$Icon.UNLOCKED_HOVER;
         } else {
            var6 = GuiLockIconButton$Icon.UNLOCKED;
         }

         this.drawTexturedModalRect(this.xPosition, this.yPosition, var6.B(), var6.c(), this.width, this.height);
      }

   }
}
