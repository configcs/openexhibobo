package client.command;

import client.util.ChatUtil;

public class Say extends Command {
   public static final String USAGE = "Say <Message>";

   public Say(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 != null) {
         if (var1.length > 0) {
            StringBuilder var3 = new StringBuilder();

            for(String var7 : var1) {
               var3.append(var7 + " ");
            }

            String var8 = var3.substring(0, var3.length() - 1);
            var8 = var8.replace("&", "§");
            ChatUtil.sendClientMessage(var8);
         }

      }
   }

   public String getHow() {
      return "Say <Message>";
   }
}
