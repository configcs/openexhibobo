package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$7 implements Callable {
   final WorldInfo this$0;

   WorldInfo$7(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      String var2 = "Unknown?";

      try {
         switch (this.this$0.K) {
            case 19132 -> var2 = "McRegion";
            case 19133 -> var2 = "Anvil";
         }
      } catch (Throwable var4) {
      }

      return String.format("0x%05X - %s", this.this$0.K, var2);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
