package net.minecraft.client.gui.stream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.stream.IngestServerTester;
import net.minecraft.util.EnumChatFormatting;
import tv.twitch.broadcast.IngestServer;

public class GuiIngestServers$ServerList extends GuiSlot {
   final GuiIngestServers E;

   public GuiIngestServers$ServerList(final GuiIngestServers var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 32, var1.height - 35, (int)((double)var2.fontRendererObj.FONT_HEIGHT * (double)3.5F));
      this.E = var1;
      this.setShowSelectionBox(false);
   }

   public int getSize() {
      return this.mc.getTwitchStream().getIngestServers().length;
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.mc.gameSettings.streamPreferredServer = this.mc.getTwitchStream().getIngestServers()[var1].serverUrl;
      this.mc.gameSettings.saveOptions();
   }

   public boolean isSelected(int var1) {
      return this.mc.getTwitchStream().getIngestServers()[var1].serverUrl.equals(this.mc.gameSettings.streamPreferredServer);
   }

   public void drawBackground() {
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      IngestServer var8 = this.mc.getTwitchStream().getIngestServers()[var1];
      String var9 = var8.serverUrl.replaceAll("\\{stream_key\\}", "");
      int var10000 = (int)var8.bitrateKbps;
      String var10 = var10000 + " kbps";
      String var11 = null;
      IngestServerTester var12 = this.mc.getTwitchStream().getIngestServerTester();
      if (var12 != null) {
         if (var8 == var12.getCurrentServer()) {
            String var14 = String.valueOf(EnumChatFormatting.GREEN);
            var9 = var14 + var9;
            float var15 = var12.getCurrentProgress();
            var10 = (int)(var15 * 100.0F) + "%";
         } else if (var1 < var12.getCurrentServerIndex()) {
            if (var8.bitrateKbps == 0.0F) {
               String var16 = String.valueOf(EnumChatFormatting.RED);
               var10 = var16 + "Down!";
            }
         } else {
            String var17 = String.valueOf(EnumChatFormatting.OBFUSCATED);
            var10 = var17 + "1234" + String.valueOf(EnumChatFormatting.RESET) + " kbps";
         }
      } else if (var8.bitrateKbps == 0.0F) {
         String var18 = String.valueOf(EnumChatFormatting.RED);
         var10 = var18 + "Down!";
      }

      var2 -= 15;
      if (this.isSelected(var1)) {
         String var19 = String.valueOf(EnumChatFormatting.BLUE);
         var11 = var19 + "(Preferred)";
      } else if (var8.defaultServer) {
         String var20 = String.valueOf(EnumChatFormatting.GREEN);
         var11 = var20 + "(Default)";
      }

      this.E.Q(GuiIngestServers.r(this.E), var8.serverName, var2 + 2, var3 + 5, 16777215);
      this.E.Q(GuiIngestServers.m(this.E), var9, var2 + 2, var3 + GuiIngestServers.C(this.E).FONT_HEIGHT + 5 + 3, 3158064);
      this.E.Q(GuiIngestServers.T(this.E), var10, this.getScrollBarX() - 5 - GuiIngestServers.X(this.E).getStringWidthCached(var10), var3 + 5, 8421504);
      if (var11 != null) {
         this.E.Q(GuiIngestServers.F(this.E), var11, this.getScrollBarX() - 5 - GuiIngestServers.N(this.E).getStringWidthCached(var11), var3 + 5 + 3 + GuiIngestServers.D(this.E).FONT_HEIGHT, 8421504);
      }

   }

   public int getScrollBarX() {
      return super.getScrollBarX() + 15;
   }
}
