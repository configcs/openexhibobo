package net.minecraft.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNoCallback;

public class Minecraft$17 implements GuiYesNoCallback {
   final Minecraft this$0;

   Minecraft$17(Minecraft var1) {
      this.this$0 = var1;
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var1) {
         this.this$0.getTwitchStream().startBroadcasting();
      }

      this.this$0.displayGuiScreen((GuiScreen)null);
   }
}
