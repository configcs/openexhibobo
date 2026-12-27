package client.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import net.minecraft.client.settings.KeyBinding;

public class KeybindUtil {
   public static void clearConflictingKeybinds(KeyBinding[] var0, KeyBinding[] var1) {
      HashSet var3 = new HashSet();
      int var4 = 0;
      if (var4 < var1.length) {
         KeyBinding var5 = var1[var4];
         var3.add(var5.getKeyCode());
         ++var4;
      }

      HashSet var9 = new HashSet(Arrays.asList(var0));
      var9.removeAll(Arrays.asList(var1));
      Iterator var10 = var9.iterator();
      if (var10.hasNext()) {
         KeyBinding var6 = (KeyBinding)var10.next();
         Integer var7 = var6.getKeyCode();
         if (var3.contains(var7)) {
            var6.setKeyCode(0);
         }
      }

   }
}
