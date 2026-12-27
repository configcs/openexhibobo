package net.minecraft.client;

import java.util.concurrent.Callable;

public class Minecraft$12 implements Callable {
   final Minecraft this$0;

   Minecraft$12(Minecraft var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      StringBuilder var2 = new StringBuilder();

      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this.this$0.gameSettings.resourcePacks)) {
         if (var2.length() > 0) {
            var2.append(", ");
         }

         var2.append(var4);
         if (this.this$0.gameSettings.incompatibleResourcePacks.contains(var4)) {
            var2.append(" (incompatible)");
         }
      }

      return var2.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
