package client.gui;

import client.minecraft.ViaLoadingBase;
import client.network.ProtocolVersionRegistry;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;

public class VersionInfoScreen extends GuiScreen {
   public final GuiScreen screen;
   public ProtocolVersionSlot protocolVersionSlot;

   public VersionInfoScreen(GuiScreen var1) {
      this.screen = var1;
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height - 25, 200, 20, "Back"));
      this.protocolVersionSlot = new ProtocolVersionSlot(this, this.mc, this.width, this.height, 32, this.height - 32);
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      this.protocolVersionSlot.actionPerformed(var1);
      if (var1.id == 1) {
         this.mc.displayGuiScreen(this.screen);
      }

   }

   public void handleMouseInput() throws IOException {
      this.protocolVersionSlot.handleMouseInput();
      super.handleMouseInput();
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.protocolVersionSlot.drawScreen(var1, var2, var3);
      GlStateManager.pushMatrix();
      GlStateManager.scale((double)2.0F, (double)2.0F, (double)2.0F);
      String var10000 = String.valueOf(EnumChatFormatting.BOLD);
      String var5 = var10000 + "ViaMCP";
      this.Q(this.fontRendererObj, var5, (this.width - this.fontRendererObj.getStringWidthCached(var5) * 2) / 4, 5, -1);
      GlStateManager.popMatrix();
      this.Q(this.fontRendererObj, "by EnZaXD/Flori2007", 1, 1, -1);
      this.Q(this.fontRendererObj, "Discord: EnZaXD#6257", 1, 11, -1);
      ProtocolVersionRegistry var6 = ProtocolVersionRegistry.getProtocolVersionRegistryForProtocolVersion(ViaLoadingBase.getINSTANCE().getProtocolVersion());
      String var7 = "Version: " + ViaLoadingBase.getINSTANCE().getProtocolVersion().getName() + " - " + var6.getText();
      String var8 = "Released: " + var6.getText_2();
      int var9 = (5 + this.fontRendererObj.FONT_HEIGHT) * 2 + 2;
      this.Q(this.fontRendererObj, String.valueOf(EnumChatFormatting.GRAY) + String.valueOf(EnumChatFormatting.BOLD) + "Version Information", (this.width - this.fontRendererObj.getStringWidthCached("Version Information")) / 2, var9, -1);
      this.Q(this.fontRendererObj, var7, (this.width - this.fontRendererObj.getStringWidthCached(var7)) / 2, var9 + this.fontRendererObj.FONT_HEIGHT, -1);
      this.Q(this.fontRendererObj, var8, (this.width - this.fontRendererObj.getStringWidthCached(var8)) / 2, var9 + this.fontRendererObj.FONT_HEIGHT * 2, -1);
      super.drawScreen(var1, var2, var3);
   }
}
