package net.minecraft.client.gui.spectator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class SpectatorMenu$MoveMenuObject implements ISpectatorMenuObject {
   public final int W;
   public final boolean i;

   public SpectatorMenu$MoveMenuObject(int var1, boolean var2) {
      this.W = var1;
      this.i = var2;
   }

   public void r(SpectatorMenu var1) {
      var1.G = this.W;
   }

   public IChatComponent getSpectatorName() {
      return this.W < 0 ? new ChatComponentText("Previous Page") : new ChatComponentText("Next Page");
   }

   public void a(float var1, int var2) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.c);
      if (this.W < 0) {
         Gui.drawModalRectWithCustomSizedTexture(0, 0, 144.0F, 0.0F, 16, 16, 256.0F, 256.0F);
      } else {
         Gui.drawModalRectWithCustomSizedTexture(0, 0, 160.0F, 0.0F, 16, 16, 256.0F, 256.0F);
      }

   }

   public boolean r() {
      return this.i;
   }
}
