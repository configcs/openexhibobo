package exhibition.management.command.impl;

import client.command.Command;
import client.util.ChatUtil;
import exhibition.Client;
import java.util.ArrayList;
import net.minecraft.util.EnumChatFormatting;

public class Help extends Command {
   public Help(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      int var3 = 1;
      if (var1 == null) {
         ArrayList var4 = new ArrayList();

         for(Command var6 : client.util.DecompilerRuntime.<Command>asIterable(Client.commandManager.getCollection())) {
            if (!var4.contains(var6.getMain())) {
               var4.add(var6.getMain());
               String var10001 = var6.getMain();
               String var7 = var6.getText();
               String var8 = var10001;
               ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var3 + ". §7" + var8 + " - " + var7);
               ++var3;
            }
         }

         ChatUtil.sendClientMessage("§4[§cE§4]§7 §cSpecify a name of a command for details about it.");
      } else if (var1.length > 0) {
         String var10 = var1[0];
         Command var11 = Client.commandManager.computeCommand(var10);
         if (var11 == null) {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 Could not find: " + var10);
            return;
         }

         ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var11.getMain() + "§7: " + var11.getText());
         if (var11.getHow() != null) {
            ChatUtil.sendClientMessage(var11.getHow());
         }
      }

   }

   public String getHow() {
      return "Help " + String.valueOf(EnumChatFormatting.ITALIC) + " [optional] " + String.valueOf(EnumChatFormatting.RESET) + "<Config>";
   }
}
