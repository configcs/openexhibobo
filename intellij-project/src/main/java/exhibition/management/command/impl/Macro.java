package exhibition.management.command.impl;

import client.command.Command;
import client.management.MacroManager;
import client.util.ChatUtil;
import client.util.Keybind;
import exhibition.Client;
import java.util.Map;
import org.lwjgl.input.Keyboard;

public class Macro extends Command {
   public Macro(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "macro <key/list> [Message/\"none\"]";
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         int var3 = 0;
         if (var1.length > 0) {
            if (var1[0].equalsIgnoreCase("list")) {
               this.sendMessage("Macros [§b" + MacroManager.hashMap.size() + "§7]");

               for(Map.Entry var11 : client.util.DecompilerRuntime.<Map.Entry>asIterable(MacroManager.hashMap.entrySet())) {
                  client.misc.Macro var12 = (client.misc.Macro)var11.getValue();
                  this.sendMessage("§7- §b" + var12.getKeybind().getText() + " §7=> §9" + var12.getText());
               }

               return;
            }

            var3 = Keyboard.getKeyIndex(var1[0].toUpperCase());
         }

         if (var3 == 0) {
            this.showUsage();
         } else if (var1.length == 1) {
            client.misc.Macro var7 = Client.macroManager.computeMacro(var3);
            if (var7 != null) {
               Keybind var10 = var7.getKeybind();
               ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var10.getText() + ": '" + var7.getText() + "'");
            } else {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 No macro found for \"" + Keyboard.getKeyName(var3) + "\"");
            }

         } else {
            StringBuilder var4 = new StringBuilder(var1[1]);

            for(int var5 = 2; var5 < var1.length; ++var5) {
               var4.append(" ").append(var1[var5]);
            }

            String var9 = var4.toString();
            client.misc.Macro var6 = Client.macroManager.computeMacro(var3);
            if (var9.equalsIgnoreCase("none") && var6 != null) {
               Client.macroManager.removeMacro(var3);
               ChatUtil.sendClientMessage("§4[§cE§4]§7 Removed Macro for \"" + Keyboard.getKeyName(var3) + "\".");
            } else if (var6 == null) {
               if (Client.macroManager.matches(var3, var9)) {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Macro successfully created!");
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 " + Keyboard.getKeyName(var3) + ": '" + var9 + "'");
               } else {
                  this.showUsage();
               }
            } else {
               var6.setText(var9);
               ChatUtil.sendClientMessage("§4[§cE§4]§7 Updated Macro key " + var6.getKeybind().getText() + " to '" + var6.getText() + "'.");
            }
         }
      }
   }
}
