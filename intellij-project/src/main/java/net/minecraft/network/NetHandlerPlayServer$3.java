package net.minecraft.network;

import java.util.concurrent.Callable;

public class NetHandlerPlayServer$3 implements Callable {
   final Packet val$packetIn;

   NetHandlerPlayServer$3(NetHandlerPlayServer var1, Packet var2) {
      this.val$packetIn = var2;
   }

   public String call() throws Exception {
      return this.val$packetIn.getClass().getCanonicalName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
