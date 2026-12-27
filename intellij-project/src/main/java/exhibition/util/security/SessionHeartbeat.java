package exhibition.util.security;

import exhibition.Client;

public class SessionHeartbeat extends Thread {
   public static final long HEARTBEAT_INTERVAL_MS = 300000L;
   public boolean running = false;
   public static final Long[] NUMBER_CACHE = new Long[]{null, 300000L};

   public SessionHeartbeat() {
      this.setDaemon(true);
      this.setName("SessionHeartbeat");
   }

   public void run() {
      this.running = true;

      while(this.running) {
         try {
            Thread.sleep(300000L);
            if (!this.running) {
            }

            if (!this.validateSession()) {
               AuthLogger.errorAuth("Session validation failed");
            }
         } catch (InterruptedException var3) {
            break;
         } catch (Exception var4) {
            AuthLogger.errorAuth("Heartbeat error: " + var4.getMessage());
            var4.printStackTrace();
            break;
         }
      }

   }

   public boolean validateSession() {
      String var1 = Client.accountUsername;
      String var2 = Client.accountPassword;
      if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
         SocketAuthClient var3 = new SocketAuthClient();

         boolean var4;
         try {
            var4 = var3.sendHeartbeat(var1, var2);
         } finally {
            var3.close();
         }

         return var4;
      } else {
         return false;
      }
   }

   public void stopThread() {
      this.running = false;
      this.interrupt();
   }
}
