package client.management;

import client.event.ChatEvent;
import client.event.Event;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.util.ChatUtil;
import exhibition.management.IrcManager;

public class IrcShoutHandler implements EventListener {
   public static final IrcShoutHandler INSTANCE = new IrcShoutHandler();

   public static IrcShoutHandler getINSTANCE() {
      return INSTANCE;
   }

   public IrcShoutHandler() {
   }

   @EventSubscribe(
      x = {ChatEvent.class}
   )
   public void onEvent(Event var1) {
      ChatEvent var2 = (ChatEvent)var1;
      String var3 = var2.getText();
      if (var3 != null && !var3.isEmpty() && var3.charAt(0) == '#') {
         var1.setCancelled(true);
         if (var3.length() == 1) {
            ChatUtil.sendClientMessage("§e[IRC] Usage: §f#§7<message>");
         } else {
            String var4 = var3.substring(1).trim();
            if (var4.isEmpty()) {
               ChatUtil.sendClientMessage("§c[IRC] Message cannot be empty");
            } else {
               IrcManager.getIrcManager().sendMessage(var4);
            }
         }
      }
   }

   public String getMain() {
      return "IRCShoutCut";
   }
}
