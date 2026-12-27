package exhibition.gui.screen;

import client.management.NotificationType;
import exhibition.Client;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.AuthLogger;
import exhibition.util.security.AuthResult;
import exhibition.util.security.MineSenseAuthClient;

public class LoginController {
   public static boolean login(GuiLoginMenu var0, String var1, String var2) {
      try {
         var0.setProgress(0.1);
         MineSenseAuthClient var4 = new MineSenseAuthClient();
         var0.setProgress(0.3);
         AuthResult var5 = var4.authenticate(var1, var2);
         var0.setProgress(0.7);
         if (var5.isSuccess()) {
            var0.setProgress((double)1.0F);
            Client.offlineMode = false;
            Client.accountUsername = var1;
            Client.accountPassword = var2;
            if (var5.uid >= 0) {
               Client.accountUid = var5.uid;
               AuthLogger.debugAuth("Forum UID: " + var5.uid);
            }

            AuthLogger.errorAuth("No UID in success response");
            NotificationManager.getInstance().postNotification("Login Successful", "Welcome back, " + var1, 3000L, NotificationType.notificationType);
            return true;
         } else if (var5.isInvalidUser()) {
            var0.onFrameUpdate();
            var0.setProgress((double)0.0F);
            NotificationManager.getInstance().postNotification("User Not Found", "You are not registered on the forum. Visit mcsense.org/forum to register.", 5000L, NotificationType.notificationType_2);
            return false;
         } else if (var5.isInvalidPassword()) {
            var0.setInvalidCredentials(true);
            var0.setProgress((double)0.0F);
            NotificationManager.getInstance().postNotification("Invalid Password", "Reset your password on the forum if needed.", 5000L, NotificationType.notificationType_2);
            return false;
         } else if (var5.isBanned()) {
            var0.onFrameUpdate();
            var0.setProgress((double)0.0F);
            NotificationManager.getInstance().postNotification("Account Banned", "Your forum account is banned.", 5000L, NotificationType.notificationType_2);
            return false;
         } else if (var5.isAccessDenied()) {
            var0.onFrameUpdate();
            var0.setProgress((double)0.0F);
            NotificationManager.getInstance().postNotification("Access Denied", "Your forum account does not have permission to use this client.", 5000L, NotificationType.notificationType_2);
            return false;
         } else if (var5.isLoginFailed()) {
            var0.onFrameUpdate();
            var0.setProgress((double)0.0F);
            NotificationManager.getInstance().postNotification("Login Failed", "Authentication failed. Please contact an administrator.", 5000L, NotificationType.notificationType_2);
            return false;
         } else {
            var0.setLoginError();
            var0.setProgress((double)0.0F);
            String var6 = var5.message != null ? var5.message : "Unknown error";
            NotificationManager.getInstance().postNotification("Auth Error", var6, 5000L, NotificationType.notificationType_2);
            return false;
         }
      } catch (Exception var7) {
         var7.printStackTrace();
         var0.setLoginError();
         var0.setProgress((double)0.0F);
         NotificationManager.getInstance().postNotification("Auth Error", "Unknown error: " + var7.getMessage(), 5000L, NotificationType.notificationType_2);
         return false;
      }
   }
}
