package net.minecraft.crash;

import java.util.concurrent.Callable;

public class CrashReport$2 implements Callable {
   CrashReport$2(CrashReport var1) {
   }

   public String call() {
      String var10000 = System.getProperty("os.name");
      return var10000 + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
