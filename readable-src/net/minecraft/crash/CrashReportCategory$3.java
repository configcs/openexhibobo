package net.minecraft.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.BlockPos;

public class CrashReportCategory$3 implements Callable {
   final BlockPos val$pos;

   CrashReportCategory$3(BlockPos var1) {
      this.val$pos = var1;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo(this.val$pos);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
