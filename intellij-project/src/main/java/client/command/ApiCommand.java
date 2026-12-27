package client.command;

import exhibition.Client;

public class ApiCommand extends Command {
   public static final String USAGE = "Api <Hypixel Api Keys>";

   public ApiCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "Api <Hypixel Api Keys>";
   }

   public void execute(String[] var1) {
      if (var1 != null) {
         if (var1.length > 0) {
            Client.INSTANCE.hypixelApiKey = var1[0];
         }

      }
   }
}
