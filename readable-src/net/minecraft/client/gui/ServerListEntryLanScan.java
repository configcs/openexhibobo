package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class ServerListEntryLanScan implements GuiListExtended$IGuiListEntry {
   public final Minecraft mc = Minecraft.getMinecraft();

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      int var10 = var3 + var5 / 2 - this.mc.fontRendererObj.FONT_HEIGHT / 2;
      this.mc.fontRendererObj.drawStringWithShadow(I18n.format("lanServer.scanning", new Object[0]), (float)(this.mc.currentScreen.width / 2 - this.mc.fontRendererObj.getStringWidthCached(I18n.format("lanServer.scanning", new Object[0])) / 2), (float)var10, 16777215);
      String var11;
      switch ((int)(Minecraft.getSystemTime() / 300L % 4L)) {
         case 0:
         default:
            var11 = "O o o";
            break;
         case 1:
         case 3:
            var11 = "o O o";
            break;
         case 2:
            var11 = "o o O";
      }

      this.mc.fontRendererObj.drawStringWithShadow(var11, (float)(this.mc.currentScreen.width / 2 - this.mc.fontRendererObj.getStringWidthCached(var11) / 2), (float)(var10 + this.mc.fontRendererObj.FONT_HEIGHT), 8421504);
   }

   public void setSelected(int var1, int var2, int var3) {
   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      return false;
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }
}
