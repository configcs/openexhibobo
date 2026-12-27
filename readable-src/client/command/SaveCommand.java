package client.command;

import client.util.ChatUtil;
import exhibition.management.ModuleManager;

public class SaveCommand extends Command {
   public static final String SAVED = "Saved";

   public SaveCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      ModuleManager.saveModules();
      ModuleManager.saveSettings();
      ChatUtil.sendClientMessage("Saved");
   }

   public String getHow() {
      return null;
   }
}
