package exhibition.management;

import client.management.OnlineUser;
import exhibition.Client;
import exhibition.util.security.AuthLogger;
import exhibition.util.security.SocketAuthClient;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;

public class OnlineUsersManager {
   public static OnlineUsersManager INSTANCE;
   public ScheduledExecutorService scheduler;
   public final Map users = new HashMap();

   public OnlineUsersManager() {
   }

   public static OnlineUsersManager getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new OnlineUsersManager();
      }

      return INSTANCE;
   }

   public void start(String var1) {
      if (!Client.offlineMode) {
         if (this.scheduler != null && !this.scheduler.isShutdown()) {
            this.scheduler.shutdown();
         }

         this.scheduler = Executors.newSingleThreadScheduledExecutor();
         this.sync();
         this.scheduler.schedule(this::sync, 5L, TimeUnit.SECONDS);
         this.scheduler.scheduleAtFixedRate(this::sync, 60L, 60L, TimeUnit.SECONDS);
         AuthLogger.debugAuth("Online users sync started");
      }
   }

   public void syncAsync() {
      if (!Client.offlineMode) {
         (new Thread(this::lambda$syncNow$0)).start();
      }
   }

   public void stop() {
      if (this.scheduler != null && !this.scheduler.isShutdown()) {
         this.scheduler.shutdownNow();
         AuthLogger.debugAuth("Online users sync stopped");
      }

   }

   public void sync() {
      if (!Client.offlineMode) {
         try {
            Minecraft var2 = Minecraft.getMinecraft();
            if (var2 == null || var2.thePlayer == null) {
               return;
            }

            String var3 = var2.thePlayer.getName();
            this.reportOnlineWithRetries(var3);
            OnlineUser[] var4 = this.fetchUsersWithRetries();
            synchronized(this.users) {
               this.users.clear();
               int var7 = var4.length;
               int var8 = 0;
               if (var8 < var7) {
                  OnlineUser var9 = var4[var8];
                  this.users.put(var9.playerName, var9);
                  ++var8;
               }
            }

            AuthLogger.debugAuth("Synced " + var4.length + " online user(s)");
         } catch (Exception var12) {
            AuthLogger.errorAuth("Error syncing online status:");
            var12.printStackTrace();
         }

      }
   }

   public void reportOnlineWithRetries(String var1) {
      int var3 = 0;
      if (var3 < 3) {
         String var4 = Client.accountUsername;
         String var5 = Client.accountPassword;
         if (var4 == null || var4.isEmpty() || var5 == null || var5.isEmpty()) {
            AuthLogger.errorAuth("No credentials available");
            return;
         }

         SocketAuthClient var6 = new SocketAuthClient();

         label99: {
            try {
               boolean var7 = var6.reportOnline(var1, var4, var5);
               if (!var7) {
                  if (var3 < 2) {
                     Thread.sleep(2000L);
                  }
                  break label99;
               }
            } catch (Exception var11) {
               var11.printStackTrace();
               break label99;
            } finally {
               var6.close();
            }

            return;
         }

         ++var3;
      }

      AuthLogger.errorAuth("Failed to report online after retries");
   }

   public OnlineUser[] fetchUsersWithRetries() {
      int var2 = 0;
      if (var2 < 3) {
         String var3 = Client.accountUsername;
         String var4 = Client.accountPassword;
         if (var3 == null || var3.isEmpty() || var4 == null || var4.isEmpty()) {
            AuthLogger.errorAuth("No credentials available");
            return new OnlineUser[0];
         }

         SocketAuthClient var5 = new SocketAuthClient();

         label102: {
            OnlineUser[] var7;
            try {
               OnlineUser[] var6 = var5.getOnlineUsers(var3, var4);
               if (var6 == null) {
                  if (var2 < 2) {
                     Thread.sleep(2000L);
                  }
                  break label102;
               }

               var7 = var6;
            } catch (Exception var11) {
               var11.printStackTrace();
               break label102;
            } finally {
               var5.close();
            }

            return var7;
         }

         ++var2;
      }

      AuthLogger.errorAuth("Failed to get online users after retries");
      return new OnlineUser[0];
   }

   public OnlineUser getOnlineUser(String var1) {
      synchronized(this.users) {
         return (OnlineUser)this.users.get(var1);
      }
   }

   public boolean isOnline(String var1) {
      synchronized(this.users) {
         return this.users.containsKey(var1);
      }
   }

   public OnlineUser[] getOnlineUsers() {
      synchronized(this.users) {
         return (OnlineUser[])this.users.values().toArray(new OnlineUser[0]);
      }
   }

   public void lambda$syncNow$0() {
      try {
         this.sync();
      } catch (Exception var2) {
         AuthLogger.errorAuth("Immediate sync error:");
         var2.printStackTrace();
      }

   }
}
