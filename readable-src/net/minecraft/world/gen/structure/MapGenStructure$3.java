package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;

public class MapGenStructure$3 implements Callable {
   final MapGenStructure this$0;

   MapGenStructure$3(MapGenStructure var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.getClass().getCanonicalName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
