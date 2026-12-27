package net.minecraft.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.minecraft.client.network.NetHandlerHandshakeMemory;

public class NetworkSystem$5 extends ChannelInitializer {
   final NetworkSystem this$0;
   public static final String a = "packet_handler";

   NetworkSystem$5(NetworkSystem var1) {
      this.this$0 = var1;
   }

   public void initChannel(Channel var1) throws Exception {
      NetworkManager var2 = new NetworkManager(EnumPacketDirection.SERVERBOUND);
      var2.setNetHandler(new NetHandlerHandshakeMemory(this.this$0.mcServer, var2));
      this.this$0.networkManagers.add(var2);
      var1.pipeline().addLast("packet_handler", var2);
   }
}
