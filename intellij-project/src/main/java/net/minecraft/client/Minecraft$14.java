package net.minecraft.client;

import java.util.concurrent.Callable;

public class Minecraft$14 implements Callable {
   final Minecraft this$0;
   public static final String a = "N/A (disabled)";

   Minecraft$14(Minecraft var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.mcProfiler.profilingEnabled ? this.this$0.mcProfiler.getNameOfLastSection() : "N/A (disabled)";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
