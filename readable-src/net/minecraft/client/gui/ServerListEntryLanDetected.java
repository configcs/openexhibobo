package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.LanServerDetector$LanServer;
import net.minecraft.client.resources.I18n;

public class ServerListEntryLanDetected implements GuiListExtended$IGuiListEntry {
   public final GuiMultiplayer o;
   public final Minecraft mc;
   public final LanServerDetector$LanServer I;
   public long S = 0L;
   public static final long d = 250L;

   public ServerListEntryLanDetected(GuiMultiplayer var1, LanServerDetector$LanServer var2) {
      this.o = var1;
      this.I = var2;
      this.mc = Minecraft.getMinecraft();
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      this.mc.fontRendererObj.drawStringWithShadow(I18n.format("lanServer.title", new Object[0]), (float)(var2 + 32 + 3), (float)(var3 + 1), 16777215);
      this.mc.fontRendererObj.drawStringWithShadow(this.I.C(), (float)(var2 + 32 + 3), (float)(var3 + 12), 8421504);
      if (this.mc.gameSettings.hideServerAddress) {
         this.mc.fontRendererObj.drawStringWithShadow(I18n.format("selectServer.hiddenAddress", new Object[0]), (float)(var2 + 32 + 3), (float)(var3 + 12 + 11), 3158064);
      } else {
         this.mc.fontRendererObj.drawStringWithShadow(this.I.J(), (float)(var2 + 32 + 3), (float)(var3 + 12 + 11), 3158064);
      }

   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.o.selectServer(var1);
      if (Minecraft.getSystemTime() - this.S < d) {
         this.o.connectToSelected();
      }

      this.S = Minecraft.getSystemTime();
      return false;
   }

   public void setSelected(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }

   public LanServerDetector$LanServer getLanServer() {
      return this.I;
   }
}
