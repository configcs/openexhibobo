package net.minecraft.world;

import java.util.concurrent.Callable;

public class World$3 implements Callable {
   final World this$0;
   public static final String a = " total; ";

   World$3(World var1) {
      this.this$0 = var1;
   }

   public String call() {
      int var10000 = this.this$0.playerEntities.size();
      return var10000 + " total; " + this.this$0.playerEntities.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
