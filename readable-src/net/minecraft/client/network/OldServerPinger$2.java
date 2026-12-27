package net.minecraft.client.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;

public class OldServerPinger$2 extends ChannelInitializer {
   final ServerAddress val$serveraddress;
   final ServerData val$server;

   OldServerPinger$2(OldServerPinger var1, ServerAddress var2, ServerData var3) {
      this.val$serveraddress = var2;
      this.val$server = var3;
   }

   public void initChannel(Channel var1) throws Exception {
      try {
         var1.config().setOption(ChannelOption.TCP_NODELAY, true);
      } catch (ChannelException var3) {
      }

      var1.pipeline().addLast(new ChannelHandler[]{new OldServerPinger$2$1(this)});
   }
}
