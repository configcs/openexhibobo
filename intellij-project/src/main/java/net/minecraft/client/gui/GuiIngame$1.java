package net.minecraft.client.gui;

import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;

public class GuiIngame$1 implements GuiYesNoCallback {
   final ServerData P;
   final GuiMultiplayer I;

   GuiIngame$1(GuiMultiplayer var1, ServerData var2) {
      this.I = var1;
      this.P = var2;
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var1) {
         this.I.mc.displayGuiScreen(new GuiConnecting(this.I, this.I.mc, this.P));
      } else {
         this.I.mc.displayGuiScreen(this.I);
      }

   }
}
