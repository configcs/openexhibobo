package client.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.lwjgl.opengl.GL11;

public class GlStateCache {
   public static Map stateCache = new HashMap();

   public static void restoreState(int var0) {
      Boolean var2 = (Boolean)stateCache.get(var0);
      if (var2 != null) {
         if (var2) {
            GL11.glEnable(var0);
         } else {
            GL11.glDisable(var0);
         }
      }

   }

   public static void restoreAll() {
      Iterator var1 = stateCache.keySet().iterator();
      if (var1.hasNext()) {
         int var2 = (Integer)var1.next();
         restoreState(var2);
      }

   }

   public static void cacheState(int var0, boolean var1) {
      stateCache.put(var0, GL11.glGetBoolean(var0));
      if (var1) {
         GL11.glEnable(var0);
      }

      GL11.glDisable(var0);
   }
}
