package exhibition.module.impl.other;

import client.management.NotificationType;
import client.minecraft.MinecraftHolder;
import client.module.misc.BanStatsAlert;
import client.util.HttpUtil;
import client.util.MathUtil;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.Connection;
import java.io.StringReader;
import net.minecraft.util.StringUtils;

public class BanStats extends Thread {
   public final BanStatsAlert banStatsAlert;
   public boolean running;
   public long lastTotal = 0L;

   public BanStats(BanStatsAlert var1) {
      this.banStatsAlert = var1;
      this.running = false;
   }

   public synchronized void start() {
      this.running = true;
      super.start();
   }

   public void run() {
      while(Client.INSTANCE != null && this.banStatsAlert.isEnabled() && this.running) {
         while(MinecraftHolder.mc.getIntegratedServer() != null || MinecraftHolder.mc.thePlayer == null || MinecraftHolder.mc.theWorld == null) {
            if (!this.running) {
               return;
            }

            Thread.yield();
         }

         try {
            Connection var2 = new Connection("https://bantracker-api.xcnya.cn/");

            try {
               HttpUtil.processConnection(var2);
               String var3 = var2.getText_3();
               if (var3 != null && !var3.trim().isEmpty()) {
                  JsonReader var4 = new JsonReader(new StringReader(var3));
                  var4.setLenient(true);
                  JsonElement var5 = (JsonElement)(new Gson()).fromJson(var4, JsonElement.class);
                  if (var5 != null && var5.isJsonObject()) {
                     JsonObject var6 = var5.getAsJsonObject();
                     if (var6.has("staff")) {
                        JsonObject var7 = var6.getAsJsonObject("staff");
                        long var8 = var7.get("total").getAsLong();
                        if (this.lastTotal != 0L && this.banStatsAlert.cumulativeBanDelta == 0L && this.banStatsAlert.timer.getElapsedTime() >= 40000L) {
                           this.lastTotal = 0L;
                           this.banStatsAlert.timer.reset();
                        }

                        long var10 = var8 - this.lastTotal;
                        if (this.lastTotal != 0L && var10 >= 4L && (Boolean)this.banStatsAlert.alert.getValue()) {
                           NotificationManager.getInstance().postNotification("Staff Activity", "Staff seem to be banning a lot. (+" + var10 + ")", 3000L, NotificationType.notificationType_2);
                        }

                        if (this.lastTotal != 0L && var10 > 0L && (Boolean)this.banStatsAlert.alert.getValue() && this.banStatsAlert.timer.getElapsedTime() >= 120000L) {
                           long var12 = (long)MathUtil.roundToMultiple((double)this.banStatsAlert.timer.getElapsedTime(), (double)50.0F);
                           String var14 = "(" + StringUtils.ticksToElapsedTime((int)var12 / 50) + ")";
                           NotificationManager.getInstance().postNotification("Staff Activity", "Staff are now active after " + var14 + " (+" + var10 + ")", 3000L, NotificationType.notificationType_2);
                        }

                        if (this.lastTotal != 0L) {
                           this.banStatsAlert.lastBanDelta = var10;
                        }

                        if (this.lastTotal != 0L && var10 != 0L) {
                           this.banStatsAlert.timer.reset();
                           this.banStatsAlert.concurrentHashMap.put(System.currentTimeMillis() + 300000L, var10);
                           BanStatsAlert var10000 = this.banStatsAlert;
                           var10000.cumulativeBanDelta += var10;
                        }

                        this.lastTotal = var8;
                        Thread.sleep(10000L);
                     } else {
                        Thread.sleep(2500L);
                     }
                  } else {
                     Thread.sleep(2500L);
                  }
               } else {
                  Thread.sleep(2500L);
               }
            } catch (Exception var18) {
               Thread.sleep(1000L);
               var18.printStackTrace();
            }
         } catch (Exception var19) {
            this.running = false;
         }
      }

   }

   public void shutdown() {
      this.running = false;
   }
}
