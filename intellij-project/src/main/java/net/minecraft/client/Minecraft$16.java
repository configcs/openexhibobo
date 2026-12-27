package net.minecraft.client;

public class Minecraft$16 implements Runnable {
   final Minecraft this$0;

   Minecraft$16(Minecraft var1) {
      this.this$0 = var1;
   }

   public void run() {
      this.this$0.refreshResources();
   }
}
