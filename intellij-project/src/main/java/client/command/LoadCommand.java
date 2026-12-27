package client.command;

import client.util.ChatUtil;
import exhibition.management.ModuleManager;

public class LoadCommand extends Command {
   public static final String LOADED = "Loaded";

   public LoadCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      ModuleManager.loadModules();
      ModuleManager.loadSettings();
      ChatUtil.sendClientMessage("Loaded");
   }

   public String getHow() {
      return null;
   }
}
