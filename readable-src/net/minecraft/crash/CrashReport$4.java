package net.minecraft.crash;

import java.util.concurrent.Callable;

public class CrashReport$4 implements Callable {
   CrashReport$4(CrashReport var1) {
   }

   public String call() {
      String var10000 = System.getProperty("java.vm.name");
      return var10000 + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
