package net.minecraft.entity;

import java.util.concurrent.Callable;

public class Entity$1 implements Callable {
   final Entity this$0;
   public static final String a = " (";

   Entity$1(Entity var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      String var10000 = EntityList.getEntityString(this.this$0);
      return var10000 + " (" + this.this$0.getClass().getCanonicalName() + ")";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
