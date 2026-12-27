package net.minecraft.client.renderer;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;

public class RenderGlobal$1 implements Callable {
   final double val$xCoord;
   final double val$yCoord;
   final double val$zCoord;

   RenderGlobal$1(RenderGlobal var1, double var2, double var4, double var6) {
      this.val$xCoord = var2;
      this.val$yCoord = var4;
      this.val$zCoord = var6;
   }

   public String call() throws Exception {
      return CrashReportCategory.getCoordinateInfo(this.val$xCoord, this.val$yCoord, this.val$zCoord);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
