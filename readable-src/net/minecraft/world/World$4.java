package net.minecraft.world;

import java.util.concurrent.Callable;

public class World$4 implements Callable {
   final World this$0;

   World$4(World var1) {
      this.this$0 = var1;
   }

   public String call() {
      return this.this$0.chunkProvider.makeString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
