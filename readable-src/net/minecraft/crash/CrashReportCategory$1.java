package net.minecraft.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

public class CrashReportCategory$1 implements Callable {
   final int val$i;
   final Block val$blockIn;

   CrashReportCategory$1(int var1, Block var2) {
      this.val$i = var1;
      this.val$blockIn = var2;
   }

   public String call() throws Exception {
      try {
         return String.format("ID #%d (%s // %s)", this.val$i, this.val$blockIn.getUnlocalizedName(), this.val$blockIn.getClass().getCanonicalName());
      } catch (Throwable var2) {
         return "ID #" + this.val$i;
      }
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
