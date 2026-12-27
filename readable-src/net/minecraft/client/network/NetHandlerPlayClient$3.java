package net.minecraft.client.network;

import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.resources.I18n;

public class NetHandlerPlayClient$3 implements Runnable {
   final String val$s1;
   final String val$s;
   final NetHandlerPlayClient this$0;

   NetHandlerPlayClient$3(NetHandlerPlayClient var1, String var2, String var3) {
      this.this$0 = var1;
      this.val$s1 = var2;
      this.val$s = var3;
   }

   public void run() {
      this.this$0.gameController.displayGuiScreen(new GuiYesNo(new NetHandlerPlayClient$3$1(this), I18n.format("multiplayer.texturePrompt.line1", new Object[0]), I18n.format("multiplayer.texturePrompt.line2", new Object[0]), 0));
   }
}
