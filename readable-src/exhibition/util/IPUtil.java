package exhibition.util;

import client.management.NotificationType;
import client.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.Connection;
import java.util.ArrayList;
import java.util.List;

public class IPUtil {
   public static final List bannedIps = new ArrayList();

   public static String fetchCurrentIp() {
      Connection var0 = new Connection("https://api.myip.com");
      HttpUtil.processConnection(var0);
      JsonObject var1 = (JsonObject)JsonParser.parseString(var0.getText_3());
      return var1 != null && var1.has("ip") ? var1.get("ip").getAsString() : null;
   }

   public static void checkCurrentIp() {
      try {
         String var1 = fetchCurrentIp();
         if (var1 != null) {
            if (bannedIps.contains(var1)) {
               NotificationManager.getInstance().postTyped("§cIP Check", "This IP has been used before, please change IP!", NotificationType.notificationType_2);
            }

            NotificationManager.getInstance().postTyped("§aIP Check", "This IP is not currently marked as banned.", NotificationType.notificationType_4);
         }

         NotificationManager.getInstance().postTyped("IP Check", "Could not check current IP.", NotificationType.notificationType);
      } catch (Exception var2) {
         var2.printStackTrace();
         NotificationManager.getInstance().postTyped("IP Check", "Could not check current IP.", NotificationType.notificationType);
      }

   }

   public static void reportBannedIp() {
      String var0 = fetchCurrentIp();
      if (var0 != null && !bannedIps.contains(var0)) {
         NotificationManager.getInstance().postTyped("IP Banned", "This IP is now temp banned, please change IP!", NotificationType.notificationType_2);
         bannedIps.add(var0);
      }

   }
}
