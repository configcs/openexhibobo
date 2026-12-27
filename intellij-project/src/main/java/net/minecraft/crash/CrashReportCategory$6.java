package net.minecraft.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.state.IBlockState;

public class CrashReportCategory$6 implements Callable {
   final IBlockState y;

   CrashReportCategory$6(IBlockState var1) {
      this.y = var1;
   }

   public String call() throws Exception {
      return this.y.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
