package client.gui;

import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;

public class ProtocolVersionSlot extends GuiSlot {
   final VersionInfoScreen versionInfoScreen;
   public static final String PVN_PREFIX = "PVN: ";

   public ProtocolVersionSlot(final VersionInfoScreen var1, Minecraft var2, int var3, int var4, int var5, int var6) {
      super(var2, var3, var4, var5 + 30, var6, 18);
      this.versionInfoScreen = var1;
   }

   public int getSize() {
      return ViaLoadingBase.getSupportedVersions().size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      ProtocolVersion var5 = (ProtocolVersion)ViaLoadingBase.getSupportedVersions().get(var1);
      ViaLoadingBase.getINSTANCE().processProtocolVersion(var5);
   }

   public boolean isSelected(int var1) {
      return false;
   }

   public void drawBackground() {
      this.versionInfoScreen.drawDefaultBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.versionInfoScreen.drawCenteredString(this.mc.fontRendererObj, (ViaLoadingBase.SUPPORTED_VERSIONS.indexOf(ViaLoadingBase.getINSTANCE().getProtocolVersion()) == var1 ? EnumChatFormatting.GREEN.toString() + String.valueOf(EnumChatFormatting.BOLD) : EnumChatFormatting.GRAY.toString()) + ((ProtocolVersion)ViaLoadingBase.getSupportedVersions().get(var1)).getName(), this.width / 2, var3 + 2, -1);
      GlStateManager.pushMatrix();
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
      this.versionInfoScreen.drawCenteredString(this.mc.fontRendererObj, "PVN: " + ((ProtocolVersion)ViaLoadingBase.getSupportedVersions().get(var1)).getVersion(), this.width, (var3 + 2) * 2 + 20, -1);
      GlStateManager.popMatrix();
   }
}
