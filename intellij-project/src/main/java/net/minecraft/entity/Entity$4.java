package net.minecraft.entity;

import java.util.concurrent.Callable;

public class Entity$4 implements Callable {
   final Entity this$0;

   Entity$4(Entity var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return this.this$0.ridingEntity.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
