package exhibition.management.command.impl;

import client.command.Command;
import client.util.ChatUtil;
import exhibition.Client;
import exhibition.management.config.ConfigManager;
import java.awt.Desktop;

public class Config extends Command {
   public Config(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 != null && var1.length >= 1) {
         ConfigManager var3 = Client.configManager;
         String var4 = var1[0];
         if ((var4.equalsIgnoreCase("add") || var4.equalsIgnoreCase("a") || var4.equalsIgnoreCase("create")) && var1.length == 2) {
            String var10 = var1[1];
            var3.createConfig(var10);
            return;
         }

         if ((var4.equalsIgnoreCase("del") || var4.equalsIgnoreCase("d") || var4.equalsIgnoreCase("delete")) && var1.length == 2) {
            String var9 = var1[1];
            var3.deleteConfig(var9);
            return;
         }

         if ((var4.equalsIgnoreCase("save") || var4.equalsIgnoreCase("s")) && var1.length == 2) {
            String var8 = var1[1];
            var3.saveConfig(var8);
            return;
         }

         if ((var4.equalsIgnoreCase("load") || var4.equalsIgnoreCase("l")) && var1.length == 2) {
            String var7 = var1[1];
            var3.loadConfig(var7);
            return;
         }

         if (var4.equalsIgnoreCase("open")) {
            try {
               if (Desktop.isDesktopSupported()) {
                  Desktop var5 = Desktop.getDesktop();
                  var5.browse(Client.configManager.getFile().toURI());
               }
            } catch (Exception var6) {
               ChatUtil.sendClientMessage("Error opening Configs directory.");
            }
         } else if (var4.equalsIgnoreCase("list")) {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 Total Configs [" + var3.getConfigNames().size() + "]");
            var3.getConfigNames().forEach((java.lang.Object p0) -> Config.lambda$fire$0(((java.lang.String) p0)));
            return;
         }
      }

      this.showUsage();
   }

   public String getHow() {
      return "<create/delete/save/load/list> [config name]";
   }

   public static void lambda$fire$0(String var0) {
      ChatUtil.sendClientMessage("§8- §7" + var0);
   }
}
