package exhibition.management.command.impl;

import client.command.Command;
import client.module.Module;
import client.util.ChatUtil;
import exhibition.Client;
import exhibition.management.ModuleManager;

public class Toggle extends Command {
   public Toggle(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         Module var2 = null;
         if (var1.length > 0) {
            var2 = Client.getModuleManager().computeModule(var1[0]);
         }

         if (var2 == null) {
            this.showUsage();
         } else if (var1.length == 1) {
            var2.toggle();
            ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var2.getMain() + " has been" + (var2.isEnabled() ? "§a Enabled." : "§c Disabled."));
         } else if (var1.length == 2 && (var1[1].equalsIgnoreCase("held") || var1[1].equalsIgnoreCase("toggle"))) {
            var2.setHoldMode(var1[1].equalsIgnoreCase("held"));
            ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var2.getMain() + " is now activated §a" + (!var2.isHoldMode() ? "on Toggle" : "on Held") + "§8.");
            ModuleManager.saveModules();
         } else {
            this.showUsage();
         }
      }
   }

   public String getHow() {
      return "toggle <module name> [held/toggle]";
   }
}
