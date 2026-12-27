package exhibition.management.command.impl;

import client.command.Command;
import client.event.EventBus;
import client.module.LegacyCategory;
import client.module.Module;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.other.ChatCommands;
import java.util.ArrayList;

public class HelpIAmmUsingABlatantClientAndNeedToPanic extends Command {
   public static final String WARNING_MESSAGE = "You're using a blatant client for fuck sake.";

   public HelpIAmmUsingABlatantClientAndNeedToPanic(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "You're using a blatant client for fuck sake.";
   }

   public void execute(String[] var1) {
      Class[] var3 = new Class[]{HUD.class, AntiBot.class, ChatCommands.class};
      ArrayList var4 = new ArrayList();

      for(Class var8 : var3) {
         var4.add((Module)Client.getModuleManager().getObjectForClass(var8));
      }

      for(Module var12 : (Module[])Client.getModuleManager().getObjArray()) {
         if (!(var12 instanceof ChatCommands) && var12.isEnabled() && !var4.contains(var12) && var12.getLegacyCategory() != LegacyCategory.legacyCategory_4) {
            var12.setEnabled(false);
            EventBus.processEventListener_2(var12);
            var12.onDisable();
         }
      }

   }
}
