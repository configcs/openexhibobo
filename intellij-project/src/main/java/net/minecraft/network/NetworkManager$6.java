package net.minecraft.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;

public class NetworkManager$6 extends ChannelInitializer {
   final NetworkManager val$networkmanager;
   public static final String a = "packet_handler";

   NetworkManager$6(NetworkManager var1) {
      this.val$networkmanager = var1;
   }

   public void initChannel(Channel var1) throws Exception {
      var1.pipeline().addLast("packet_handler", this.val$networkmanager);
   }
}
