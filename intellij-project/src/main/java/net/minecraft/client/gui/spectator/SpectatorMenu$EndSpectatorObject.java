package net.minecraft.client.gui.spectator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class SpectatorMenu$EndSpectatorObject implements ISpectatorMenuObject {
   public static final String a = "Close menu";

   public SpectatorMenu$EndSpectatorObject() {
   }

   public void r(SpectatorMenu var1) {
      var1.Y();
   }

   public IChatComponent getSpectatorName() {
      return new ChatComponentText("Close menu");
   }

   public void a(float var1, int var2) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.c);
      Gui.drawModalRectWithCustomSizedTexture(0, 0, 128.0F, 0.0F, 16, 16, 256.0F, 256.0F);
   }

   public boolean r() {
      return true;
   }
}
