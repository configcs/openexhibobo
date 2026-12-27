package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import exhibition.module.impl.other.BanStats;
import exhibition.util.Timer;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BanStatsAlert extends Module {
   public BanStats banStats;
   public long lastBanDelta;
   public long totalRecentDelta;
   public long cumulativeBanDelta;
   public final Timer timer = new Timer();
   public final ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
   public final Setting alert = new Setting("ALERT", false, "Notifies you if BanStats notices spikes in bans.");

   public BanStatsAlert(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.alert);
   }

   public void onEnable() {
      this.banStats = new BanStats(this);
   }

   public void onDisable() {
      this.banStats.shutdown();
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (!this.banStats.running) {
         this.timer.reset();

         try {
            this.banStats.start();
         } catch (Exception var9) {
            this.banStats.shutdown();
            this.banStats = new BanStats(this);
         }
      }

      try {
         long var3 = 0L;
         Iterator var5 = this.concurrentHashMap.entrySet().iterator();

         while(var5.hasNext()) {
            Map.Entry var6 = (Map.Entry)var5.next();
            if ((Long)var6.getKey() < System.currentTimeMillis()) {
               var5.remove();
            } else {
               long var7 = (Long)var6.getValue();
               var3 += var7;
            }
         }

         this.totalRecentDelta = var3;
      } catch (Exception var10) {
      }

   }
}
