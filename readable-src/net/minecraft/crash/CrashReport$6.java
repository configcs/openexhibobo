package net.minecraft.crash;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.List;
import java.util.concurrent.Callable;

public class CrashReport$6 implements Callable {
   CrashReport$6(CrashReport var1) {
   }

   public String call() {
      RuntimeMXBean var2 = ManagementFactory.getRuntimeMXBean();
      List var3 = var2.getInputArguments();
      int var4 = 0;
      StringBuilder var5 = new StringBuilder();

      for(String var7 : client.util.DecompilerRuntime.<String>asIterable(var3)) {
         if (var7.startsWith("-X")) {
            if (var4++ > 0) {
               var5.append(" ");
            }

            var5.append(var7);
         }
      }

      return String.format("%d total; %s", var4, var5.toString());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
