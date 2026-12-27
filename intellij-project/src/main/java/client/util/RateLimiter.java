package client.util;

import java.util.HashMap;
import java.util.Map;

public class RateLimiter {
   public static final Map lastUseTimes = new HashMap();

   public static boolean tryAcquire(String var0, long var1) {
      synchronized(lastUseTimes) {
         long var4 = System.currentTimeMillis();
         Long var6 = (Long)lastUseTimes.get(var0);
         if (var6 == null) {
            var6 = new Long(var4);
            lastUseTimes.put(var0, var6);
         }

         long var7 = var6;
         if (var4 < var7 + var1) {
            return false;
         } else {
            lastUseTimes.put(var0, new Long(var4));
            return true;
         }
      }
   }
}
