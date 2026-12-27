package client.management;

import exhibition.Client;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.realms.RealmsBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class RealmsNotificationManager {
   public static final Logger LOGGER = LogManager.getLogger();
   public static final String REALMS_MAIN_SCREEN_CLASS = "com.mojang.realmsclient.RealmsMainScreen";
   public static Boolean boolVal;

   public RealmsNotificationManager() {
   }

   public static boolean isRealmsAvailable() {
      if (boolVal == null) {
         boolVal = detectRealmsAvailability();
      }

      return boolVal;
   }

   public static boolean detectRealmsAvailability() {
      if (Client.isArmLinux()) {
         return false;
      } else {
         try {
            Class.forName("com.mojang.realmsclient.RealmsMainScreen");
            return true;
         } catch (Throwable var1) {
            return false;
         }
      }
   }

   public static void processGuiScreen(GuiScreen var0) {
      if (isRealmsAvailable()) {
         try {
            (new RealmsBridge()).switchToRealms(var0);
         } catch (Throwable var2) {
            LOGGER.error("Realms module missing", var2);
         }

      }
   }

   public static GuiScreen getGuiScreenForGuiScreen(GuiScreen var0) {
      if (!isRealmsAvailable()) {
         return null;
      } else {
         try {
            return (new RealmsBridge()).getNotificationScreen(var0);
         } catch (Throwable var2) {
            LOGGER.error("Realms notifications unavailable", var2);
            return null;
         }
      }
   }
}
