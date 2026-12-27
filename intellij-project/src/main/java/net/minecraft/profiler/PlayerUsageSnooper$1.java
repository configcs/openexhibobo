package net.minecraft.profiler;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.util.HttpUtil;

public class PlayerUsageSnooper$1 extends TimerTask {
   final PlayerUsageSnooper k;

   PlayerUsageSnooper$1(PlayerUsageSnooper var1) {
      this.k = var1;
   }

   public void run() {
      if (this.k.playerStatsCollector.isSnooperEnabled()) {
         HashMap var1;
         synchronized(this.k.syncLock) {
            var1 = Maps.newHashMap(this.k.clientStats);
            if (this.k.selfCounter == 0) {
               var1.putAll(this.k.snooperStats);
            }

            var1.put("snooper_count", this.k.selfCounter++);
            var1.put("snooper_token", this.k.uniqueID);
         }

         HttpUtil.postMap(this.k.serverUrl, var1, true);
      }

   }
}
