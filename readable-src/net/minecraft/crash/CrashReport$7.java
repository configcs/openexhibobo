package net.minecraft.crash;

import java.util.concurrent.Callable;
import net.minecraft.world.gen.layer.IntCache;

public class CrashReport$7 implements Callable {
   CrashReport$7(CrashReport var1) {
   }

   public String call() throws Exception {
      return IntCache.getCacheSizes();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
