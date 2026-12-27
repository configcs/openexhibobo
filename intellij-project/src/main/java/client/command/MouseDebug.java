package client.command;

import client.util.ChatUtil;

public class MouseDebug extends Command {
   public MouseDebug(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "";
   }

   public void execute(String[] var1) {
      if (var1.length == 0) {
         ChatUtil.sendClientMessage("Mouse debug usage: .mousedebug [on|off]");
      } else {
         String var3 = var1[0].toLowerCase();
         if (!var3.equals("on") && !var3.equals("true")) {
            if (!var3.equals("off") && !var3.equals("false")) {
               ChatUtil.sendClientMessage("Invalid argument. Use 'on' or 'off'.");
            } else {
               client.misc.MouseDebug.setEnabled(false);
               ChatUtil.sendClientMessage("Mouse debugging disabled.");
            }
         } else {
            client.misc.MouseDebug.setEnabled(true);
            ChatUtil.sendClientMessage("Mouse debugging enabled. Check console for debug output.");
         }

      }
   }
}
