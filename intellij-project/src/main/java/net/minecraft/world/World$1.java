package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;

public class World$1 implements Callable {
   final BlockPos val$pos;

   World$1(World var1, BlockPos var2) {
      this.val$pos = var2;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo(this.val$pos);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
