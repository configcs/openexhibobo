package exhibition.module.impl.other;

import client.command.Command;
import client.event.ChatEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.Setting;
import exhibition.management.command.CommandManager;
import java.util.Arrays;

public class ChatCommands extends Module {
   public String prefixKey = "CHAT-PREFIX";

   public ChatCommands(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.prefixKey, new Setting(this.prefixKey, ".", "Command prefix."));
   }

   @EventSubscribe(
      x = {ChatEvent.class}
   )
   public void onEvent(Event var1) {
      ChatEvent var3 = (ChatEvent)var1;
      String var4 = (String)((Setting)this.settingMap.get(this.prefixKey)).getValue();
      if (var3.getText().startsWith(var4)) {
         var1.setCancelled(true);
         String[] var5 = var3.getText().substring(var4.length()).split(" ");
         String var6 = var5[0].toLowerCase();
         Command var7 = (Command)CommandManager.hashMap.get(var6);
         if (var7 == null) {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 Command \"" + var6 + "\" does not exist!");
         } else {
            if (var5.length > 1) {
               String[] var8 = (String[])Arrays.copyOfRange(var5, 1, var5.length);
               var7.execute(var8);
            } else {
               var7.execute((String[])null);
            }

         }
      }
   }
}
