package exhibition.management.command.impl;

import client.command.Command;
import net.minecraft.client.Minecraft;

public class Clear extends Command {
   public static final String CLEAR = "Clear";

   public Clear(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      Minecraft.getMinecraft().ingameGUI.getChatGUI().clearChatMessages();
   }

   public String getHow() {
      return "Clear";
   }
}
