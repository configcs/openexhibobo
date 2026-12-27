package net.minecraft.tileentity;

import java.util.concurrent.Callable;

public class TileEntity$1 implements Callable {
   final TileEntity this$0;
   public static final String a = " // ";

   TileEntity$1(TileEntity var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      String var10000 = (String)TileEntity.classToNameMap.get(this.this$0.getClass());
      return var10000 + " // " + this.this$0.getClass().getCanonicalName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
