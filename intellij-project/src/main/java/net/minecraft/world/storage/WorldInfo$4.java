package net.minecraft.world.storage;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;

public class WorldInfo$4 implements Callable {
   final WorldInfo this$0;

   WorldInfo$4(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo((double)this.this$0.N, (double)this.this$0.Q, (double)this.this$0.m);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
