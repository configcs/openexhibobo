package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer$2 implements Callable {
   final MinecraftServer this$0;
   public static final String a = "N/A (disabled)";

   MinecraftServer$2(MinecraftServer var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.theProfiler.profilingEnabled ? this.this$0.theProfiler.getNameOfLastSection() : "N/A (disabled)";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
