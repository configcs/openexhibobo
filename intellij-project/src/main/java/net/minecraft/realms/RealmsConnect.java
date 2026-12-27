package net.minecraft.realms;

import net.minecraft.network.NetworkManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RealmsConnect {
   public static final Logger LOGGER = LogManager.getLogger();
   public final RealmsScreen onlineScreen;
   public volatile boolean aborted = false;
   public NetworkManager connection;
   public static final String b = "Realms-connect-task";

   public RealmsConnect(RealmsScreen var1) {
      this.onlineScreen = var1;
   }

   public void connect(String var1, int var2) {
      Realms.setConnectedToRealms(true);
      (new RealmsConnect$1(this, "Realms-connect-task", var1, var2)).start();
   }

   public void abort() {
      this.aborted = true;
   }

   public void tick() {
      if (this.connection != null) {
         if (this.connection.isChannelOpen()) {
            this.connection.processReceivedPackets();
         } else {
            this.connection.checkDisconnected();
         }
      }

   }
}
