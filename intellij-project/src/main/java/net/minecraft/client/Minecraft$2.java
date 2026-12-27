package net.minecraft.client;

public class Minecraft$2 extends Thread {
   final Minecraft this$0;
   public static final long a = 2147483647L;

   Minecraft$2(Minecraft var1, String var2) {
      super(var2);
      this.this$0 = var1;
   }

   public void run() {
      while(this.this$0.running) {
         try {
            Thread.sleep(a);
         } catch (InterruptedException var3) {
         }
      }

   }
}
