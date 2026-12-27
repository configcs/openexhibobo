package exhibition.management.command.impl;

import client.command.Command;
import client.event.EventBus;
import client.module.Module;
import client.util.ChatUtil;
import exhibition.Client;

public class FixEvents extends Command {
   public FixEvents(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "Resets event registry in case they are bugged.";
   }

   public void execute(String[] var1) {
      for(Module var6 : (Module[])Client.getModuleManager().getObjArray()) {
         if (!var6.isEnabled()) {
            EventBus.processEventListener_2(var6);
         }
      }

      ChatUtil.sendClientMessage("§4[§cE§4]§7 Force unregistered all disabled modules.");
   }
}
