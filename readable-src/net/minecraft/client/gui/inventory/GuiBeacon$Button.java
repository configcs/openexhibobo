package net.minecraft.client.gui.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiBeacon$Button extends GuiButton {
   public final ResourceLocation h;
   public final int i;
   public final int P;
   public boolean D;

   public GuiBeacon$Button(int var1, int var2, int var3, ResourceLocation var4, int var5, int var6) {
      super(var1, var2, var3, 22, 22, "");
      this.h = var4;
      this.i = var5;
      this.P = var6;
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         var1.getTextureManager().bindTexture(GuiBeacon.beaconGuiTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         short var5 = 219;
         int var6 = 0;
         if (!this.enabled) {
            var6 += this.width * 2;
         } else if (this.D) {
            var6 += this.width * 1;
         } else if (this.hovered) {
            var6 += this.width * 3;
         }

         this.drawTexturedModalRect(this.xPosition, this.yPosition, var6, var5, this.width, this.height);
         if (!GuiBeacon.beaconGuiTextures.equals(this.h)) {
            var1.getTextureManager().bindTexture(this.h);
         }

         this.drawTexturedModalRect(this.xPosition + 2, this.yPosition + 2, this.i, this.P, 18, 18);
      }

   }

   public boolean S() {
      return this.D;
   }

   public void E(boolean var1) {
      this.D = var1;
   }
}
