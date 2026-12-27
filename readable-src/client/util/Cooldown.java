package client.util;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;

public class Cooldown {
   public static final Map lastUseTimes = new HashMap();

   public static boolean tryUse(String var0, int var1) {
      synchronized(lastUseTimes) {
         int var3 = Minecraft.getMinecraft().entityRenderer.frameCounter;
         Integer var4 = (Integer)lastUseTimes.get(var0);
         if (var4 == null) {
            var4 = new Integer(var3);
            lastUseTimes.put(var0, var4);
         }

         int var5 = var4;
         if (var3 > var5 && var3 < var5 + var1) {
            return false;
         } else {
            lastUseTimes.put(var0, new Integer(var3));
            return true;
         }
      }
   }
}
