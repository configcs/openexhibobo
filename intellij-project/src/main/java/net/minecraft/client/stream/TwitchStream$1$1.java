package net.minecraft.client.stream;

public class TwitchStream$1$1 extends Thread {
   final TwitchStream$1 n;

   TwitchStream$1$1(TwitchStream$1 var1, String var2) {
      super(var2);
      this.n = var1;
   }

   public void run() {
      this.n.o.shutdownStream();
   }
}
