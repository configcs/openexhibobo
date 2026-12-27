package client.util;

import java.util.HashMap;
import java.util.Iterator;

public class SettingMap extends HashMap {
   public void processHashMap(HashMap var1) {
      Iterator var3 = var1.keySet().iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();
         if (this.containsKey(var4)) {
            ((Setting)this.get(var4)).processSetting((Setting)var1.get(var4));
         }
      }

   }
}
