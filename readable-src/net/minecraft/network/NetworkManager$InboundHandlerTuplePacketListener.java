package net.minecraft.network;

import io.netty.util.concurrent.GenericFutureListener;

public class NetworkManager$InboundHandlerTuplePacketListener {
   public final Packet packet;
   public final GenericFutureListener[] futureListeners;

   public NetworkManager$InboundHandlerTuplePacketListener(Packet var1, GenericFutureListener[] var2) {
      this.packet = var1;
      this.futureListeners = var2;
   }
}
