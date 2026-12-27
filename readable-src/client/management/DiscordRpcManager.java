package client.management;

import exhibition.Client;

public class DiscordRpcManager {
   public static DiscordRichPresence discordRichPresence;

   public static boolean start() {
      if (Client.isArmLinux()) {
         return false;
      } else {
         try {
            discordRichPresence = new DiscordRichPresence();
            return discordRichPresence.start();
         } catch (Exception | NoClassDefFoundError var1) {
            discordRichPresence = null;
            ((Throwable)var1).printStackTrace();
            return false;
         }
      }
   }

   public static void updatePresence(String var0, String var1) {
      if (Client.discordRpcEnabled && discordRichPresence != null) {
         try {
            discordRichPresence.updatePresence(var0, var1);
         } catch (Exception var3) {
            var3.printStackTrace();
         }

      }
   }
}
