package net.minecraft.network;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;

public class NetworkManager$4 implements Runnable {
   final EnumConnectionState i;
   final EnumConnectionState y;
   final Packet val$inPacket;
   final GenericFutureListener[] val$futureListeners;
   final NetworkManager this$0;

   NetworkManager$4(NetworkManager var1, EnumConnectionState var2, EnumConnectionState var3, Packet var4, GenericFutureListener[] var5) {
      this.this$0 = var1;
      this.i = var2;
      this.y = var3;
      this.val$inPacket = var4;
      this.val$futureListeners = var5;
   }

   public void run() {
      if (this.i != this.y) {
         this.this$0.setConnectionState(this.i);
      }

      ChannelFuture var1 = this.this$0.channel.writeAndFlush(this.val$inPacket);
      if (this.val$futureListeners != null) {
         var1.addListeners(this.val$futureListeners);
      }

      var1.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }
}
