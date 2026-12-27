package net.minecraft.crash;

import java.util.concurrent.Callable;

public class CrashReport$1 implements Callable {
   public static final String a = "1.8.9";

   CrashReport$1(CrashReport var1) {
   }

   public String call() {
      return "1.8.9";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
