package client.util;

import client.minecraft.IReflector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReflectionCleanupManager {
   public static final List REFLECTORS = Collections.synchronizedList(new ArrayList());
   public static boolean isResolved = false;

   public static void processIReflector(IReflector var0) {
      if (!isResolved) {
         REFLECTORS.add(var0);
      } else {
         var0.initialize();
      }

   }

   public static void initializeAll() {
      if (!isResolved) {
         for(IReflector var2 : client.util.DecompilerRuntime.<IReflector>asIterable(REFLECTORS)) {
            var2.initialize();
         }

         isResolved = true;
      }

   }
}
