package net.minecraft.crash;

import java.util.concurrent.Callable;

public class CrashReportCategory$2 implements Callable {
   final int val$blockData;

   CrashReportCategory$2(int var1) {
      this.val$blockData = var1;
   }

   public String call() throws Exception {
      if (this.val$blockData < 0) {
         return "Unknown? (Got " + this.val$blockData + ")";
      } else {
         String var1 = String.format("%4s", Integer.toBinaryString(this.val$blockData)).replace(" ", "0");
         return String.format("%1$d / 0x%1$X / 0b%2$s", this.val$blockData, var1);
      }
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
