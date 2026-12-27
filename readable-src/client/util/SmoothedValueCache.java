package client.util;

import java.util.HashMap;
import java.util.Map;

public class SmoothedValueCache {
   public static Map cache = new HashMap();
   public static VersionCounter versionCounter = new VersionCounter(1);

   public static float getSmoothedValue(int var0, float var1, float var2, float var3) {
      synchronized(cache) {
         Integer var5 = var0;
         SmoothFloat var6 = (SmoothFloat)cache.get(var5);
         if (var6 == null) {
            var6 = new SmoothFloat(var1, var2, var3);
            cache.put(var5, var6);
         }

         float var7 = var6.update(var1, var2, var3);
         return var7;
      }
   }

   public static int getVersion() {
      synchronized(versionCounter) {
         return versionCounter.getAndIncrement();
      }
   }

   public static void clearCache() {
      synchronized(cache) {
         cache.clear();
      }
   }
}
