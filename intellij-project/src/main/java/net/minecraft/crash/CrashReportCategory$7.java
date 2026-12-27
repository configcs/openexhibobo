package net.minecraft.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.BlockPos;

public class CrashReportCategory$7 implements Callable {
   final BlockPos i;

   CrashReportCategory$7(BlockPos var1) {
      this.i = var1;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo(this.i);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
