package net.minecraft.crash;

import java.util.concurrent.Callable;

public class CrashReport$3 implements Callable {
   CrashReport$3(CrashReport var1) {
   }

   public String call() {
      String var10000 = System.getProperty("java.version");
      return var10000 + ", " + System.getProperty("java.vendor");
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
