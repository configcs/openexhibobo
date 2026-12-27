package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;

public class Chunk$2 implements Callable {
   final BlockPos val$pos;

   Chunk$2(Chunk var1, BlockPos var2) {
      this.val$pos = var2;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo(this.val$pos);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
