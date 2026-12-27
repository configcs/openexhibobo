package client.command;

import client.util.ChatUtil;
import net.minecraft.client.gui.GuiScreen;

public class CopyName extends Command {
   public static final String COPIED_MESSAGE = "§4[§cE§4]§7 §7Copied name to clipboard!";

   public CopyName(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "";
   }

   public void execute(String[] var1) {
      if (this.mc.thePlayer != null) {
         GuiScreen.setClipboardString(this.mc.thePlayer.getName());
      }

      ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Copied name to clipboard!");
   }
}
